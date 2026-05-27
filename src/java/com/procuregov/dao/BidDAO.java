package com.procuregov.dao;

import com.procuregov.beans.BidBean;
import java.sql.SQLException;
import java.util.List;

/**
 * BidDAO — Interface defining all bid-related database operations.
 *
 * @author Mosito Qhasho (2333952)
 */
public interface BidDAO {

    /**
     * Persists a new bid. Enforces one-bid-per-tender per supplier at the DAO level.
     *
     * @param bid a fully populated {@link BidBean}
     * @return the generated bid ID
     * @throws SQLException on any database error (including duplicate bid)
     */
    int submitBid(BidBean bid) throws SQLException;

    /**
     * Checks whether a supplier has already submitted a bid for a tender.
     *
     * @param tenderId   the tender to check
     * @param supplierId the supplier to check
     * @return true if a bid already exists
     * @throws SQLException on any database error
     */
    boolean hasBid(int tenderId, int supplierId) throws SQLException;

    /**
     * Returns all bids submitted by a specific supplier (for supplier dashboard).
     *
     * @param supplierId the supplier's user ID
     * @return list of the supplier's bids
     * @throws SQLException on any database error
     */
    List<BidBean> findBySupplier(int supplierId) throws SQLException;

    /**
     * Returns all bids for a given tender (for evaluation panel).
     * Must not be used to show bids to other suppliers.
     *
     * @param tenderId the tender ID
     * @return list of bids for that tender
     * @throws SQLException on any database error
     */
    List<BidBean> findByTender(int tenderId) throws SQLException;

    /**
     * Finds a single bid by its primary key.
     *
     * @param bidId the bid ID
     * @return the matching {@link BidBean}, or null
     * @throws SQLException on any database error
     */
    BidBean findById(int bidId) throws SQLException;

    /**
     * Updates a bid's status (e.g., Awarded, Not Awarded).
     *
     * @param bidId     the bid ID
     * @param newStatus the new status value
     * @throws SQLException on any database error
     */
    void updateStatus(int bidId, String newStatus) throws SQLException;
}
