package com.procuregov.dao.impl;

import com.procuregov.beans.AwardBean;
import com.procuregov.dao.AwardDAO;
import com.procuregov.util.DBUtil;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * AwardDAOImpl — Concrete implementation of {@link AwardDAO}.
 * Handles award notice creation and retrieval using the JNDI connection pool.
 *
 * @author Mosito Qhasho (2333952)
 */
public class AwardDAOImpl implements AwardDAO {

    private static final Logger LOGGER = Logger.getLogger(AwardDAOImpl.class.getName());

    /**
     * Persists a new award record.
     *
     * @param award fully populated AwardBean
     * @throws SQLException on any database error
     */
    @Override
    public void createAward(AwardBean award) throws SQLException {
        String sql = "INSERT INTO awards (tender_id, winning_bid_id, awarded_by, awarded_value, justification) "
                   + "VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, award.getTenderId());
            ps.setInt(2, award.getWinningBidId());
            ps.setInt(3, award.getAwardedBy());
            ps.setBigDecimal(4, award.getAwardedValue());
            ps.setString(5, award.getJustification());
            ps.executeUpdate();
            LOGGER.log(Level.INFO, "Award created for tender={0}", award.getTenderId());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating award for tender=" + award.getTenderId(), e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    /**
     * Retrieves the award record for a given tender, joining tender, bid, and user details.
     *
     * @param tenderId the tender ID
     * @return the AwardBean, or null if not yet awarded
     * @throws SQLException on any database error
     */
    @Override
    public AwardBean findByTender(int tenderId) throws SQLException {
        String sql = "SELECT a.*, t.reference_number AS tender_reference, t.title AS tender_title, "
                   + "u.full_name AS supplier_name, officer.full_name AS awarded_by_name "
                   + "FROM awards a "
                   + "JOIN tenders t ON a.tender_id = t.tender_id "
                   + "JOIN bids b ON a.winning_bid_id = b.bid_id "
                   + "JOIN users u ON b.supplier_id = u.user_id "
                   + "JOIN users officer ON a.awarded_by = officer.user_id "
                   + "WHERE a.tender_id = ?";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, tenderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                AwardBean a = new AwardBean();
                a.setAwardId(rs.getInt("award_id"));
                a.setTenderId(rs.getInt("tender_id"));
                a.setTenderReference(rs.getString("tender_reference"));
                a.setTenderTitle(rs.getString("tender_title"));
                a.setWinningBidId(rs.getInt("winning_bid_id"));
                a.setSupplierName(rs.getString("supplier_name"));
                a.setAwardedBy(rs.getInt("awarded_by"));
                a.setAwardedByName(rs.getString("awarded_by_name"));
                a.setAwardedValue(rs.getBigDecimal("awarded_value"));
                a.setJustification(rs.getString("justification"));
                Timestamp ts = rs.getTimestamp("award_date");
                if (ts != null) a.setAwardDate(ts.toLocalDateTime());
                return a;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding award for tender=" + tenderId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return null;
    }
}
