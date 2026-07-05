package com.pii.shieldservice.domain;

public class PIINotFoundException extends RuntimeException {

    /**
     * Creates a new PIINotFoundException for the given ID.
     *
     * @param id the ID of the PII record that was not found
     */
    public PIINotFoundException(final String id) {
        super("The PII with ID " + id + " was not found.");
    }

}
