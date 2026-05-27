package com.procuregov.dao.impl;

import com.procuregov.beans.BidBean;
import com.procuregov.dao.BidDAO;
import com.procuregov.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * BidDAOImpl — Concrete implementation of {@link BidDAO}.
 * Uses JNDI connection pool via DBUtil. No JDBC code exists in Servlets or JSPs.
 *
 * @author Mosito Qhasho (2333952)
 */
public class BidDAOImpl implements BidDAO {

    private static final Logger LOGGER = Logger.getLogger(BidDAOImpl.class.getName());

    /**
     * Persists a new bid. The UNIQUE constraint on (tender_id, supplier_id)
     * in the database provides an extra safety net beyond the Servlet-layer check.
     *
     * @param bid fully populated BidBean
     * @return generated bid ID
     * @throws SQLException on any database error including duplicate bid
     */
    @Override
    public int submitBid(BidBean bid) throws SQLException {
        String sql = "INSERT INTO bids (tender_id, supplier_id, bid_amount, technical_statement, delivery_days, document_file_path) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, bid.getTenderId());
            ps.setInt(2, bid.getSupplierId());
            ps.setBigDecimal(3, bid.getBidAmount());
            ps.setString(4, bid.getTechnicalStatement());
            ps.setInt(5, bid.getDeliveryDays());
            ps.setString(6, bid.getDocumentFilePath());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error submitting bid for tender=" + bid.getTenderId(), e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return -1;
    }

    /**
     * Checks whether a supplier has already submitted a bid for a tender.
     *
     * @param tenderId   the tender to check
     * @param supplierId the supplier to check
     * @return true if a bid already exists
     * @throws SQLException on any database error
     */
    @Override
    public boolean hasBid(int tenderId, int supplierId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bids WHERE tender_id = ? AND supplier_id = ?";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, tenderId);
            ps.setInt(2, supplierId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking hasBid tender=" + tenderId + " supplier=" + supplierId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return false;
    }

    /**
     * Returns all bids submitted by a specific supplier for their dashboard.
     * Suppliers may only see their own bids; this method enforces that by filtering on supplier_id.
     *
     * @param supplierId the supplier's user ID
     * @return list of the supplier's bids
     * @throws SQLException on any database error
     */
    @Override
    public List<BidBean> findBySupplier(int supplierId) throws SQLException {
        String sql = "SELECT b.*, t.title AS tender_title, t.reference_number AS tender_reference, t.status AS tender_status "
                   + "FROM bids b JOIN tenders t ON b.tender_id = t.tender_id "
                   + "WHERE b.supplier_id = ? ORDER BY b.submitted_at DESC";
        List<BidBean> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, supplierId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching bids for supplier=" + supplierId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return list;
    }

    /**
     * Returns all bids for a given tender (used by officers and committee members).
     *
     * @param tenderId the tender ID
     * @return list of bids for that tender
     * @throws SQLException on any database error
     */
    @Override
    public List<BidBean> findByTender(int tenderId) throws SQLException {
        String sql = "SELECT b.*, u.full_name AS supplier_name, t.title AS tender_title, "
                   + "t.reference_number AS tender_reference, t.status AS tender_status "
                   + "FROM bids b "
                   + "JOIN users u ON b.supplier_id = u.user_id "
                   + "JOIN tenders t ON b.tender_id = t.tender_id "
                   + "WHERE b.tender_id = ? ORDER BY b.bid_amount ASC";
        List<BidBean> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, tenderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching bids for tender=" + tenderId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return list;
    }

    /**
     * Finds a single bid by its primary key.
     *
     * @param bidId the bid ID
     * @return the matching BidBean, or null
     * @throws SQLException on any database error
     */
    @Override
    public BidBean findById(int bidId) throws SQLException {
        String sql = "SELECT b.*, u.full_name AS supplier_name, t.title AS tender_title, "
                   + "t.reference_number AS tender_reference, t.status AS tender_status "
                   + "FROM bids b "
                   + "JOIN users u ON b.supplier_id = u.user_id "
                   + "JOIN tenders t ON b.tender_id = t.tender_id "
                   + "WHERE b.bid_id = ?";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bidId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding bid id=" + bidId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return null;
    }

    /**
     * Updates a bid's status field.
     *
     * @param bidId     the bid ID
     * @param newStatus the new status value
     * @throws SQLException on any database error
     */
    @Override
    public void updateStatus(int bidId, String newStatus) throws SQLException {
        String sql = "UPDATE bids SET status = ? WHERE bid_id = ?";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, newStatus);
            ps.setInt(2, bidId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating bid status id=" + bidId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    /**
     * Maps a ResultSet row to a BidBean.
     *
     * @param rs the current ResultSet row
     * @return populated BidBean
     * @throws SQLException if column access fails
     */
    private BidBean mapRow(ResultSet rs) throws SQLException {
        BidBean b = new BidBean();
        b.setBidId(rs.getInt("bid_id"));
        b.setTenderId(rs.getInt("tender_id"));
        b.setSupplierId(rs.getInt("supplier_id"));
        b.setBidAmount(rs.getBigDecimal("bid_amount"));
        b.setTechnicalStatement(rs.getString("technical_statement"));
        b.setDeliveryDays(rs.getInt("delivery_days"));
        b.setDocumentFilePath(rs.getString("document_file_path"));
        b.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("submitted_at");
        if (ts != null) b.setSubmittedAt(ts.toLocalDateTime());
        // Optional joined columns (won't throw if absent)
        try { b.setSupplierName(rs.getString("supplier_name")); } catch (SQLException ignored) {}
        try { b.setTenderTitle(rs.getString("tender_title")); } catch (SQLException ignored) {}
        try { b.setTenderReference(rs.getString("tender_reference")); } catch (SQLException ignored) {}
        try { b.setTenderStatus(rs.getString("tender_status")); } catch (SQLException ignored) {}
        return b;
    }
}
