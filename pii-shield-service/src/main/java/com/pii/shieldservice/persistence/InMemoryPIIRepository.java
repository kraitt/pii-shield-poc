package com.pii.shieldservice.persistence;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.pii.shieldservice.domain.PII;
import com.pii.shieldservice.domain.PIIRepository;

import org.springframework.stereotype.Repository;

@Repository
public final class InMemoryPIIRepository implements PIIRepository {

    /** In-memory store of PII records, keyed by ID. */
    private static final Map<String, PII> PIIS = new ConcurrentHashMap<>();

    @Override
    public Iterable<PII> findAll() {
        return PIIS.values();
    }

    @Override
    public Optional<PII> findById(final String id) {
        return existsById(id) ? Optional.of(PIIS.get(id)) : Optional.empty();
    }

    @Override
    public boolean existsById(final String id) {
        return PIIS.get(id) != null;
    }

    @Override
    public PII save(final PII pii) {
        PIIS.put(pii.id(), pii);
        return pii;
    }

    @Override
    public void deleteById(final String id) {
        PIIS.remove(id);
    }

}
