package com.procuregov.dao.impl;

import com.procuregov.beans.UserBean;
import com.procuregov.dao.UserDAO;
import com.procuregov.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UserDAOImpl — all user-related SQL operations.
 *
 * CHANGES vs original:
 *   - incrementFailedAttempts()  — new method, UPDATE + SELECT on failed_login_attempts column
 *   - resetFailedAttempts()      — new method, sets failed_login_attempts = 0
 *
 * REQUIRED DATABASE CHANGE:
 *   ALTER TABLE users ADD COLUMN failed_login_attempts INT NOT NULL DEFAULT 0;
 *   (run this SQL once in MySQL before deploying)
 */
public class UserDAOImpl implements UserDAO {

    private static final Logger LOGGER = Logger.getLogger(UserDAOImpl.class.getName());

    // -----------------------------------------------------------------------
    // Register a new supplier
    // -----------------------------------------------------------------------
    @Override
    public void registerSupplier(UserBean user) throws SQLException {
        final String sql =
            "INSERT INTO users (role_id, full_name, reg_number, email, physical_address, " +
            "contact_number, password_hash) " +
            "VALUES ((SELECT role_id FROM roles WHERE role_name = 'SUPPLIER'), ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getRegNumber());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhysicalAddress());
            ps.setString(5, user.getContactNumber());
            ps.setString(6, user.getPasswordHash());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error registering supplier: " + user.getEmail(), e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    // -----------------------------------------------------------------------
    // Find user by email (used during login)
    // -----------------------------------------------------------------------
    @Override
    public UserBean findByEmail(String email) throws SQLException {
        final String sql =
            "SELECT u.*, r.role_name FROM users u " +
            "JOIN roles r ON u.role_id = r.role_id " +
            "WHERE u.email = ?";

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding user by email: " + email, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return null;
    }

    // -----------------------------------------------------------------------
    // Find user by ID
    // -----------------------------------------------------------------------
    @Override
    public UserBean findById(int userId) throws SQLException {
        final String sql =
            "SELECT u.*, r.role_name FROM users u " +
            "JOIN roles r ON u.role_id = r.role_id " +
            "WHERE u.user_id = ?";

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding user by id: " + userId, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return null;
    }

    // -----------------------------------------------------------------------
    // Return all evaluators (committee members + officers who can score)
    // -----------------------------------------------------------------------
    @Override
    public List<UserBean> findAllEvaluators() throws SQLException {
        final String sql =
            "SELECT u.*, r.role_name FROM users u " +
            "JOIN roles r ON u.role_id = r.role_id " +
            "WHERE r.role_name IN ('EVALUATION_COMMITTEE_MEMBER', 'PROCUREMENT_OFFICER')";

        List<UserBean> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching evaluators", e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return list;
    }

    // -----------------------------------------------------------------------
    // Generate a unique supplier registration number (e.g. SUP-0001)
    // -----------------------------------------------------------------------
    @Override
    public String generateSupplierRegNumber() throws SQLException {
        final String sql =
            "SELECT COUNT(*) FROM users u " +
            "JOIN roles r ON u.role_id = r.role_id " +
            "WHERE r.role_name = 'SUPPLIER'";

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            int count = rs.next() ? rs.getInt(1) : 0;
            return String.format("SUP-%04d", count + 1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error generating supplier reg number", e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    // -----------------------------------------------------------------------
    // Lock an account for N minutes
    // -----------------------------------------------------------------------
    @Override
    public void lockAccount(String email, int lockMinutes) throws SQLException {
        final String sql =
            "UPDATE users SET locked = TRUE, " +
            "locked_until = DATE_ADD(NOW(), INTERVAL ? MINUTE) " +
            "WHERE email = ?";

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, lockMinutes);
            ps.setString(2, email);
            ps.executeUpdate();
            LOGGER.log(Level.WARNING, "Account locked for {0} minutes: {1}", new Object[]{lockMinutes, email});
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error locking account: " + email, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    // -----------------------------------------------------------------------
    // Unlock an account (called when lockout period has expired)
    // -----------------------------------------------------------------------
    @Override
    public void unlockAccount(String email) throws SQLException {
        final String sql =
            "UPDATE users SET locked = FALSE, locked_until = NULL WHERE email = ?";

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ps.executeUpdate();
            LOGGER.log(Level.INFO, "Account unlocked: {0}", email);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error unlocking account: " + email, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    // -----------------------------------------------------------------------
    // NEW: Increment failed_login_attempts for this specific email.
    // Returns the NEW count so LoginServlet can decide whether to lock.
    // This operates only on the row for this email — other users are untouched.
    // -----------------------------------------------------------------------
    @Override
    public int incrementFailedAttempts(String email) throws SQLException {
        final String updateSql =
            "UPDATE users SET failed_login_attempts = failed_login_attempts + 1 WHERE email = ?";
        final String selectSql =
            "SELECT failed_login_attempts FROM users WHERE email = ?";

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();

            // Increment
            PreparedStatement update = conn.prepareStatement(updateSql);
            update.setString(1, email);
            update.executeUpdate();

            // Read back the new value
            PreparedStatement select = conn.prepareStatement(selectSql);
            select.setString(1, email);
            ResultSet rs = select.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error incrementing failed attempts for: " + email, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
        return 0;
    }

    // -----------------------------------------------------------------------
    // NEW: Reset failed_login_attempts to 0 for this specific email.
    // Called on successful login OR after an account is auto-unlocked.
    // -----------------------------------------------------------------------
    @Override
    public void resetFailedAttempts(String email) throws SQLException {
        final String sql =
            "UPDATE users SET failed_login_attempts = 0 WHERE email = ?";

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ps.executeUpdate();
            LOGGER.log(Level.INFO, "Failed attempts reset for: {0}", email);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error resetting failed attempts for: " + email, e);
            throw e;
        } finally {
            DBUtil.close(conn);
        }
    }

    // -----------------------------------------------------------------------
    // Private helper: maps a ResultSet row to a UserBean
    // -----------------------------------------------------------------------
    private UserBean mapRow(ResultSet rs) throws SQLException {
        UserBean u = new UserBean();
        u.setUserId(rs.getInt("user_id"));
        u.setRoleId(rs.getInt("role_id"));
        u.setRoleName(rs.getString("role_name"));
        u.setFullName(rs.getString("full_name"));
        u.setRegNumber(rs.getString("reg_number"));
        u.setEmail(rs.getString("email"));
        u.setPhysicalAddress(rs.getString("physical_address"));
        u.setContactNumber(rs.getString("contact_number"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setLocked(rs.getBoolean("locked"));

        Timestamp lockedUntil = rs.getTimestamp("locked_until");
        if (lockedUntil != null) {
            u.setLockedUntil(lockedUntil.toLocalDateTime());
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            u.setCreatedAt(createdAt.toLocalDateTime());
        }
        return u;
    }
}
