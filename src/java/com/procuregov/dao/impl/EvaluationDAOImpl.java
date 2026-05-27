package com.procuregov.dao.impl;

import com.procuregov.beans.EvaluationScoreBean;
import com.procuregov.dao.EvaluationDAO;
import com.procuregov.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * EvaluationDAOImpl — Concrete implementation of {@link EvaluationDAO}.
 * Scores are persisted per evaluator per bid. Final scores are computed by averaging
 * all evaluators' weighted totals for a bid.
 *
 * @author Mosito Qhasho (2333952)
 */
public class EvaluationDAOImpl implements EvaluationDAO {

    private static final Logger LOGGER = Logger.getLogger(EvaluationDAOImpl.class.getName());

    /**
     * Saves an evaluator's score for a bid. Uses INSERT ... ON DUPLICATE KEY UPDATE
     * to allow re-scoring before all evaluators have finished.
     *
     * @param score the EvaluationScoreBean to persist
     * @throws SQLException on any database error
     */
    @Override
    public void saveScore(EvaluationScoreBean score) throws SQLException {
        String sql = "INSERT INTO evaluation_scores (bid_id, evaluator_id, price_score, technical_score, delivery_score, weighted_total) "
                   + "VALUES (?, ?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE price_score=VALUES(price_score), technical_score=VALUES(technical_score), "
                   + "delivery_score=VALUES(delivery_score), weighted_total=VALUES(weighted_total), scored_at=NOW()";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, score.getBidId());
            ps.setInt(2, score.getEvaluatorId());
            ps.setDouble(3, score.getPriceScore());
            ps.setDouble(4, score.getTechnicalScore());
            ps.setDouble(5, score.getDeliveryScore());
            ps.setDouble(6, score.getWeightedTotal());
            ps.executeUpdate();
            LOGGER.log(Level.INFO, "Score saved: bid={0} evaluator={1}", new Object[]{score.getBidId(), score.getEvaluatorId()});
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving score", e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    /**
     * Retrieves a specific evaluator's score for a specific bid.
     *
     * @param bidId       the bid ID
     * @param evaluatorId the evaluator's user ID
     * @return the EvaluationScoreBean, or null if not yet scored
     * @throws SQLException on any database error
     */
    @Override
    public EvaluationScoreBean findScore(int bidId, int evaluatorId) throws SQLException {
        String sql = "SELECT es.*, u.full_name AS evaluator_name FROM evaluation_scores es "
                   + "JOIN users u ON es.evaluator_id = u.user_id "
                   + "WHERE es.bid_id = ? AND es.evaluator_id = ?";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bidId);
            ps.setInt(2, evaluatorId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding score bid=" + bidId + " evaluator=" + evaluatorId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return null;
    }

    /**
     * Returns all scores submitted for a particular bid.
     *
     * @param bidId the bid ID
     * @return list of all evaluator scores for that bid
     * @throws SQLException on any database error
     */
    @Override
    public List<EvaluationScoreBean> findScoresByBid(int bidId) throws SQLException {
        String sql = "SELECT es.*, u.full_name AS evaluator_name FROM evaluation_scores es "
                   + "JOIN users u ON es.evaluator_id = u.user_id WHERE es.bid_id = ?";
        List<EvaluationScoreBean> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bidId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching scores for bid=" + bidId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return list;
    }

    /**
     * Computes the average weighted total score across all evaluators for a bid.
     *
     * @param bidId the bid ID
     * @return the final averaged score, or 0.0 if no scores exist
     * @throws SQLException on any database error
     */
    @Override
    public double computeFinalScore(int bidId) throws SQLException {
        String sql = "SELECT AVG(weighted_total) FROM evaluation_scores WHERE bid_id = ?";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bidId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error computing final score for bid=" + bidId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return 0.0;
    }

    /**
     * Checks if all evaluators have scored all bids for a tender.
     * Used to auto-trigger the Evaluated status transition after each score submission.
     *
     * @param tenderId     the tender ID
     * @param evaluatorIds list of evaluator user IDs
     * @return true if every evaluator has scored every bid
     * @throws SQLException on any database error
     */
    @Override
    public boolean allScoresSubmitted(int tenderId, List<Integer> evaluatorIds) throws SQLException {
        if (evaluatorIds == null || evaluatorIds.isEmpty()) return false;
        // Count how many (bid, evaluator) pairs exist vs. how many are expected
        String sql = "SELECT COUNT(*) FROM evaluation_scores es "
                   + "JOIN bids b ON es.bid_id = b.bid_id "
                   + "WHERE b.tender_id = ?";
        String bidCountSql = "SELECT COUNT(*) FROM bids WHERE tender_id = ?";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();

            PreparedStatement ps2 = conn.prepareStatement(bidCountSql);
            ps2.setInt(1, tenderId);
            ResultSet rs2 = ps2.executeQuery();
            int bidCount = rs2.next() ? rs2.getInt(1) : 0;

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, tenderId);
            ResultSet rs = ps.executeQuery();
            int scoreCount = rs.next() ? rs.getInt(1) : 0;

            int expected = bidCount * evaluatorIds.size();
            return expected > 0 && scoreCount >= expected;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking allScoresSubmitted tender=" + tenderId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    /**
     * Maps a ResultSet row to an EvaluationScoreBean.
     *
     * @param rs the current ResultSet row
     * @return populated EvaluationScoreBean
     * @throws SQLException if column access fails
     */
    private EvaluationScoreBean mapRow(ResultSet rs) throws SQLException {
        EvaluationScoreBean s = new EvaluationScoreBean();
        s.setScoreId(rs.getInt("score_id"));
        s.setBidId(rs.getInt("bid_id"));
        s.setEvaluatorId(rs.getInt("evaluator_id"));
        s.setPriceScore(rs.getDouble("price_score"));
        s.setTechnicalScore(rs.getDouble("technical_score"));
        s.setDeliveryScore(rs.getDouble("delivery_score"));
        s.setWeightedTotal(rs.getDouble("weighted_total"));
        Timestamp ts = rs.getTimestamp("scored_at");
        if (ts != null) s.setScoredAt(ts.toLocalDateTime());
        try { s.setEvaluatorName(rs.getString("evaluator_name")); } catch (SQLException ignored) {}
        return s;
    }
}
