package com.procuregov.dao;

import com.procuregov.beans.UserBean;
import java.sql.SQLException;
import java.util.List;

/**
 * UserDAO — Defines all user-related database operations.
 * All implementations must use JNDI DataSource (via DBUtil).
 *
 * No SQL should appear in Servlets or JSPs.
 *
 * @author Mosito Qhasho (2333952)
 */
public interface UserDAO {

    /**
     * Registers a new supplier account.
     *
     * @param user fully populated UserBean
     * @throws SQLException database error
     */
    void registerSupplier(UserBean user) throws SQLException;

    /**
     * Finds a user by email (case-insensitive).
     *
     * @param email user email
     * @return UserBean or null if not found
     * @throws SQLException database error
     */
    UserBean findByEmail(String email) throws SQLException;

    /**
     * Finds a user by primary key.
     *
     * @param userId user ID
     * @return UserBean or null
     * @throws SQLException database error
     */
    UserBean findById(int userId) throws SQLException;

    /**
     * Retrieves all Evaluation Committee Members.
     *
     * @return list of evaluators
     * @throws SQLException database error
     */
    List<UserBean> findAllEvaluators() throws SQLException;

    /**
     * Generates supplier registration number in format SUP-00001.
     *
     * @return generated registration number
     * @throws SQLException database error
     */
    String generateSupplierRegNumber() throws SQLException;

    /**
     * Locks a user account for a specific duration.
     * This sets is_locked = 1 and calculates locked_until timestamp.
     *
     * @param email user email
     * @param minutes lock duration in minutes
     * @throws SQLException database error
     */
    void lockAccount(String email, int minutes) throws SQLException;

    /**
     * Unlocks a user account manually or automatically.
     * Clears both is_locked and locked_until fields.
     *
     * @param email user email
     * @throws SQLException database error
     */
    void unlockAccount(String email) throws SQLException;
    
    /**
     * Increments the failed_login_attempts counter for the given email by 1.
     * @return the NEW counter value after incrementing
     */
    int incrementFailedAttempts(String email) throws SQLException;

    /**
     * Resets the failed_login_attempts counter to 0 for the given email.
     * Called on successful login and after an account is auto-unlocked.
     */
    void resetFailedAttempts(String email) throws SQLException;
}