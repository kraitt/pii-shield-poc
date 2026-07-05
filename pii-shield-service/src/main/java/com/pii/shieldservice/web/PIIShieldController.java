package com.pii.shieldservice.web;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.pii.shieldservice.domain.PII;
import com.pii.shieldservice.domain.PIIService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("pii")
public final class PIIShieldController {

    /** Logger for this controller. */
    private static final Logger LOG =
            LoggerFactory.getLogger(PIIShieldController.class);

    /** Service used to manage PII records. */
    private final PIIService piiService;

    /**
     * Creates a new PIIShieldController.
     *
     * @param service the PII service to use
     */
    public PIIShieldController(final PIIService service) {
        this.piiService = service;
    }

    /**
     * Returns the full list of PII records.
     *
     * @return all PII records
     */
    @GetMapping
    public Iterable<PII> get() {
        LOG.info("Fetching the list of PII");
        return piiService.viewPIIList();
    }

    /**
     * Returns the PII record with the given ID.
     *
     * @param id the PII ID
     * @return the matching PII record
     */
    @GetMapping("{id}")
    public PII getById(@PathVariable final String id) {
        LOG.info("Fetching PII with ID {}", id);
        return piiService.viewPIIDetails(id);
    }

    /**
     * Creates a new PII record.
     *
     * @param pii the PII record to create
     * @return the created PII record
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PII post(@Valid @RequestBody final PII pii) {
        LOG.info("Adding a new PII with ID {}", pii.id());
        LOG.info("Following payload {}", pii);
        return piiService.addPII(pii);
    }

    /**
     * Deletes the PII record with the given ID.
     *
     * @param id the PII ID
     */
    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable final String id) {
        LOG.info("Deleting PII with ID {}", id);
        piiService.removePII(id);
    }

    /**
     * Updates the PII record with the given ID.
     *
     * @param id the PII ID
     * @param pii the new PII data
     * @return the updated PII record
     */
    @PutMapping("{id}")
    public PII put(@PathVariable final String id,
            @Valid @RequestBody final PII pii) {
        LOG.info("Updating PII with ID {}", id);
        return piiService.editPII(id, pii);
    }

}
