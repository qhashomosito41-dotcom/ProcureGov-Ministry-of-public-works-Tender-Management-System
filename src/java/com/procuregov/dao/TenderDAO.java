package com.procuregov.dao;

import com.procuregov.beans.TenderBean;
import java.sql.SQLException;
import java.util.List;

/**
 * TenderDAO — Interface defining all tender-related database operations.
 *
 * @author Mosito Qhasho (2333952)
 */
public interface TenderDAO {

    /**
     * Persists a new tender (in Draft status).
     *
     * @param tender a fully populated {@link TenderBean}
     * @return the generated tender ID
     * @throws SQLException on any database error
     */
    int createTender(TenderBean tender) throws SQLException;

    /**
     * Updates an existing tender. Only allowed when status is Draft.
     *
     * @param tender the updated {@link TenderBean}
     * @throws SQLException on any database error
     */
    void updateTender(TenderBean tender) throws SQLException;

    /**
     * Finds a tender by its primary key.
     *
     * @param tenderId the tender ID
     * @return the matching {@link TenderBean}, or null
     * @throws SQLException on any database error
     */
    TenderBean findById(int tenderId) throws SQLException;

    /**
     * Returns all tenders, optionally filtered by status and/or category.
     *
     * @param status   filter value, or null for all statuses
     * @param category filter value, or null for all categories
     * @return list of matching tenders
     * @throws SQLException on any database error
     */
    List<TenderBean> findAll(String status, String category) throws SQLException;

    /**
     * Returns all tenders with Open status.
     *
     * @return list of open tenders
     * @throws SQLException on any database error
     */
    List<TenderBean> findOpenTenders() throws SQLException;

    /**
     * Returns tenders in Closed or Under Evaluation status (for committee access).
     *
     * @return list of tenders ready for evaluation
     * @throws SQLException on any database error
     */
    List<TenderBean> findTendersForEvaluation() throws SQLException;

    /**
     * Transitions a tender to a new status. Enforces permitted transitions.
     *
     * @param tenderId  the tender to update
     * @param newStatus the target status
     * @throws SQLException on any database error
     */
    void updateStatus(int tenderId, String newStatus) throws SQLException;

    /**
     * Generates a unique reference number in the format MPW-YYYY-NNNN.
     * Uniqueness is guaranteed by a database sequence check.
     *
     * @return the generated reference number
     * @throws SQLException on any database error
     */
    String generateReferenceNumber() throws SQLException;

    /**
     * Automatically closes tenders whose closing_datetime has passed.
     * Called on each page load of tender list to keep status current.
     *
     * @throws SQLException on any database error
     */
    void autoClosePastDeadlineTenders() throws SQLException;
}
