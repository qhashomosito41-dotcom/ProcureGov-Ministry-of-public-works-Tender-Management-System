package com.procuregov.dao;

import com.procuregov.beans.EvaluationScoreBean;
import java.sql.SQLException;
import java.util.List;

/**
 * EvaluationDAO — Interface for all evaluation scoring database operations.
 *
 * @author Mosito Qhasho (2333952)
 */
public interface EvaluationDAO {

    /**
     * Saves an evaluator's score for a bid.
     *
     * @param score the {@link EvaluationScoreBean} to persist
     * @throws SQLException on any database error
     */
    void saveScore(EvaluationScoreBean score) throws SQLException;

    /**
     * Retrieves a specific evaluator's score for a specific bid.
     *
     * @param bidId       the bid ID
     * @param evaluatorId the evaluator's user ID
     * @return the score bean, or null if not yet scored
     * @throws SQLException on any database error
     */
    EvaluationScoreBean findScore(int bidId, int evaluatorId) throws SQLException;

    /**
     * Returns all scores submitted for a particular bid.
     *
     * @param bidId the bid ID
     * @return list of all evaluator scores for that bid
     * @throws SQLException on any database error
     */
    List<EvaluationScoreBean> findScoresByBid(int bidId) throws SQLException;

    /**
     * Computes the average (final) weighted total score across all evaluators for a bid.
     *
     * @param bidId the bid ID
     * @return the final averaged score, or 0.0 if no scores exist
     * @throws SQLException on any database error
     */
    double computeFinalScore(int bidId) throws SQLException;

    /**
     * Checks if all evaluators have scored all bids for a tender.
     * Used to trigger the automatic "Evaluated" status transition.
     *
     * @param tenderId     the tender ID
     * @param evaluatorIds list of evaluator user IDs assigned to this tender
     * @return true if every evaluator has scored every bid
     * @throws SQLException on any database error
     */
    boolean allScoresSubmitted(int tenderId, List<Integer> evaluatorIds) throws SQLException;
}
