package com.pii.shieldservice.domain;

import org.springframework.stereotype.Service;

@Service
public final class PIIService {

    /** Repository used to persist and retrieve PII records. */
    private final PIIRepository piiRepository;

    /**
     * Creates a new PIIService.
     *
     * @param repository the PII repository to use
     */
    public PIIService(final PIIRepository repository) {
        this.piiRepository = repository;
    }

    /**
     * Returns the full list of PII records.
     *
     * @return all PII records
     */
    public Iterable<PII> viewPIIList() {
        return piiRepository.findAll();
    }

    /**
     * Returns the PII record with the given ID.
     *
     * @param id the PII ID
     * @return the matching PII record
     */
    public PII viewPIIDetails(final String id) {
        return piiRepository.findById(id)
                .orElseThrow(() -> new PIINotFoundException(id));
    }

    /**
     * Adds a new PII record.
     *
     * @param pii the PII record to add
     * @return the saved PII record
     */
    public PII addPII(final PII pii) {
        if (piiRepository.existsById(pii.id())) {
            throw new PIIAlreadyExistsException(pii.id());
        }
        return piiRepository.save(pii);
    }

    /**
     * Removes the PII record with the given ID.
     *
     * @param id the PII ID
     */
    public void removePII(final String id) {
        piiRepository.deleteById(id);
    }

    /**
     * Updates the PII record with the given ID, creating it if it does
     * not already exist.
     *
     * @param id the PII ID
     * @param pii the new PII data
     * @return the updated (or created) PII record
     */
    public PII editPII(final String id, final PII pii) {
        return piiRepository.findById(id)
                .map(existingPII -> {
                    var piiToUpdate = new PII(
                            existingPII.id(),
                            pii.cardNumber(),
                            pii.accountNumber(),
                            pii.sortCode(),
                            pii.policyNumber()
                    );
                    return piiRepository.save(piiToUpdate);
                })
                .orElseGet(() -> addPII(pii));
    }

}
