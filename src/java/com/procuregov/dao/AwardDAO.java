package com.procuregov.dao;

import com.procuregov.beans.AwardBean;
import java.sql.SQLException;

/**
 * AwardDAO — Interface for contract award database operations.
 *
 * @author Mosito Qhasho (2333952)
 */
public interface AwardDAO {

    /**
     * Persists a new award record.
     *
     * @param award the fully populated {@link AwardBean}
     * @throws SQLException on any database error
     */
    void createAward(AwardBean award) throws SQLException;

    /**
     * Retrieves the award record for a given tender.
     *
     * @param tenderId the tender ID
     * @return the {@link AwardBean}, or null if not yet awarded
     * @throws SQLException on any database error
     */
    AwardBean findByTender(int tenderId) throws SQLException;
}
