package com.pii.shieldservice.domain;

public class PIIAlreadyExistsException extends RuntimeException {

    /**
     * Creates a new PIIAlreadyExistsException for the given ID.
     *
     * @param id the ID of the PII record that already exists
     */
    public PIIAlreadyExistsException(final String id) {
        super("A PII with ID " + id + " already exists.");
    }

}
