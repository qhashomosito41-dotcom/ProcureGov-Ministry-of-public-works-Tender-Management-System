package com.procuregov.dao.impl;

import com.procuregov.beans.TenderBean;
import com.procuregov.dao.TenderDAO;
import com.procuregov.util.DBUtil;

import java.sql.*;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * TenderDAOImpl — Concrete implementation of {@link TenderDAO}.
 * All database access uses the JNDI pooled DataSource from DBUtil.
 *
 * @author Mosito Qhasho (2333952)
 */
public class TenderDAOImpl implements TenderDAO {

    private static final Logger LOGGER = Logger.getLogger(TenderDAOImpl.class.getName());

    /**
     * Persists a new tender record in Draft status.
     *
     * @param tender fully populated TenderBean
     * @return generated tender ID
     * @throws SQLException on any database error
     */
    @Override
    public int createTender(TenderBean tender) throws SQLException {
        String sql = "INSERT INTO tenders (created_by, reference_number, title, category, description, estimated_value, closing_datetime, notice_file_path, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Draft')";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, tender.getCreatedBy());
            ps.setString(2, tender.getReferenceNumber());
            ps.setString(3, tender.getTitle());
            ps.setString(4, tender.getCategory());
            ps.setString(5, tender.getDescription());
            ps.setBigDecimal(6, tender.getEstimatedValue());
            ps.setTimestamp(7, Timestamp.valueOf(tender.getClosingDatetime()));
            ps.setString(8, tender.getNoticeFilePath());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating tender", e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return -1;
    }

    /**
     * Updates an existing tender — only permitted while status is Draft.
     *
     * @param tender updated TenderBean
     * @throws SQLException on any database error
     */
    @Override
    public void updateTender(TenderBean tender) throws SQLException {
        String sql = "UPDATE tenders SET title=?, category=?, description=?, estimated_value=?, closing_datetime=?, notice_file_path=? "
                   + "WHERE tender_id=? AND status='Draft'";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tender.getTitle());
            ps.setString(2, tender.getCategory());
            ps.setString(3, tender.getDescription());
            ps.setBigDecimal(4, tender.getEstimatedValue());
            ps.setTimestamp(5, Timestamp.valueOf(tender.getClosingDatetime()));
            ps.setString(6, tender.getNoticeFilePath());
            ps.setInt(7, tender.getTenderId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating tender id=" + tender.getTenderId(), e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    /**
     * Finds a tender by primary key.
     *
     * @param tenderId the tender ID
     * @return matching TenderBean or null
     * @throws SQLException on any database error
     */
    @Override
    public TenderBean findById(int tenderId) throws SQLException {
        String sql = "SELECT t.*, u.full_name AS created_by_name FROM tenders t "
                   + "JOIN users u ON t.created_by = u.user_id WHERE t.tender_id = ?";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, tenderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding tender id=" + tenderId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return null;
    }

    /**
     * Returns all tenders, optionally filtered by status and/or category.
     *
     * @param status   filter or null
     * @param category filter or null
     * @return list of matching tenders
     * @throws SQLException on any database error
     */
    @Override
    public List<TenderBean> findAll(String status, String category) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT t.*, u.full_name AS created_by_name FROM tenders t JOIN users u ON t.created_by = u.user_id WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.isEmpty()) { sql.append(" AND t.status = ?"); params.add(status); }
        if (category != null && !category.isEmpty()) { sql.append(" AND t.category = ?"); params.add(category); }
        sql.append(" ORDER BY t.created_at DESC");

        List<TenderBean> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all tenders", e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return list;
    }

    /**
     * Returns all tenders with Open status.
     *
     * @return list of open tenders
     * @throws SQLException on any database error
     */
    @Override
    public List<TenderBean> findOpenTenders() throws SQLException {
        return findAll("Open", null);
    }

    /**
     * Returns tenders in Closed or Under Evaluation status.
     *
     * @return list of tenders ready for evaluation
     * @throws SQLException on any database error
     */
    @Override
    public List<TenderBean> findTendersForEvaluation() throws SQLException {
        String sql = "SELECT t.*, u.full_name AS created_by_name FROM tenders t JOIN users u ON t.created_by = u.user_id "
                   + "WHERE t.status IN ('Closed','Under Evaluation','Evaluated') ORDER BY t.updated_at DESC";
        List<TenderBean> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching evaluation tenders", e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return list;
    }

    /**
     * Transitions a tender to a new status.
     *
     * @param tenderId  the tender to update
     * @param newStatus the target status
     * @throws SQLException on any database error
     */
    @Override
    public void updateStatus(int tenderId, String newStatus) throws SQLException {
        String sql = "UPDATE tenders SET status = ? WHERE tender_id = ?";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, newStatus);
            ps.setInt(2, tenderId);
            ps.executeUpdate();
            LOGGER.log(Level.INFO, "Tender {0} status updated to {1}", new Object[]{tenderId, newStatus});
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating tender status id=" + tenderId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    /**
     * Generates a unique reference number in format MPW-YYYY-NNNN.
     *
     * @return generated reference number
     * @throws SQLException on any database error
     */
    @Override
    public String generateReferenceNumber() throws SQLException {
        int year = Year.now().getValue();
        String sql = "SELECT COUNT(*) FROM tenders WHERE YEAR(created_at) = ?";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, year);
            ResultSet rs = ps.executeQuery();
            int count = 0;
            if (rs.next()) count = rs.getInt(1);
            return String.format("MPW-%d-%04d", year, count + 1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error generating reference number", e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    /**
     * Automatically closes Open tenders whose closing_datetime has passed.
     *
     * @throws SQLException on any database error
     */
    @Override
    public void autoClosePastDeadlineTenders() throws SQLException {
        String sql = "UPDATE tenders SET status = 'Closed' WHERE status = 'Open' AND closing_datetime < NOW()";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.prepareStatement(sql).executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error auto-closing tenders", e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    /**
     * Maps a ResultSet row to a TenderBean.
     *
     * @param rs the current ResultSet row
     * @return populated TenderBean
     * @throws SQLException if column access fails
     */
    private TenderBean mapRow(ResultSet rs) throws SQLException {
        TenderBean t = new TenderBean();
        t.setTenderId(rs.getInt("tender_id"));
        t.setCreatedBy(rs.getInt("created_by"));
        t.setCreatedByName(rs.getString("created_by_name"));
        t.setReferenceNumber(rs.getString("reference_number"));
        t.setTitle(rs.getString("title"));
        t.setCategory(rs.getString("category"));
        t.setDescription(rs.getString("description"));
        t.setEstimatedValue(rs.getBigDecimal("estimated_value"));
        Timestamp cl = rs.getTimestamp("closing_datetime");
        if (cl != null) t.setClosingDatetime(cl.toLocalDateTime());
        t.setNoticeFilePath(rs.getString("notice_file_path"));
        t.setStatus(rs.getString("status"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) t.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) t.setUpdatedAt(ua.toLocalDateTime());
        return t;
    }
}
