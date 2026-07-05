package com.pii.shieldservice.domain;

import java.util.Optional;

public interface PIIRepository {

    /**
     * Returns all stored PII records.
     *
     * @return all PII records
     */
    Iterable<PII> findAll();

    /**
     * Finds a PII record by its ID.
     *
     * @param id the PII ID
     * @return the matching PII record, if present
     */
    Optional<PII> findById(String id);

    /**
     * Checks whether a PII record exists for the given ID.
     *
     * @param id the PII ID
     * @return true if a record exists, false otherwise
     */
    boolean existsById(String id);

    /**
     * Saves a PII record.
     *
     * @param pii the PII record to save
     * @return the saved PII record
     */
    PII save(PII pii);

    /**
     * Deletes the PII record with the given ID.
     *
     * @param id the PII ID
     */
    void deleteById(String id);

}
