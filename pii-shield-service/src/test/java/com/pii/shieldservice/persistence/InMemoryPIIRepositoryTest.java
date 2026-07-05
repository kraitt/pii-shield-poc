package com.pii.shieldservice.persistence;

import java.util.ArrayList;
import java.util.List;

import com.pii.shieldservice.domain.PII;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryPIIRepositoryTest {

    private final InMemoryPIIRepository repository = new InMemoryPIIRepository();
    private final List<String> savedIds = new ArrayList<>();

    // The repository backs onto a static map, so remove everything this test saved
    // to keep tests independent of each other and of execution order.
    @AfterEach
    void cleanUp() {
        savedIds.forEach(repository::deleteById);
    }

    private PII savePII(String id) {
        var pii = new PII(id, "4111111111111111", "12345678", "12-34-56", "65-43-21");
        repository.save(pii);
        savedIds.add(id);
        return pii;
    }

    @Test
    @DisplayName("save stores the PII and returns it")
    void whenSaveThenPIIStoredAndReturned() {
        var pii = new PII("repo-save", "4111111111111111", "12345678", "12-34-56", "65-43-21");

        PII saved = repository.save(pii);
        savedIds.add(pii.id());

        assertThat(saved).isEqualTo(pii);
        assertThat(repository.findById(pii.id())).contains(pii);
    }

    @Test
    @DisplayName("save overwrites an existing PII with the same ID")
    void whenSaveWithExistingIdThenPIIOverwritten() {
        savePII("repo-overwrite");
        var updated = new PII("repo-overwrite", "5105105105105100", "87654321", "65 43 21", "12 34 56");

        repository.save(updated);

        assertThat(repository.findById("repo-overwrite")).contains(updated);
    }

    @Test
    @DisplayName("findAll returns every saved PII")
    void whenFindAllThenAllSavedPIIReturned() {
        var first = savePII("repo-all-1");
        var second = savePII("repo-all-2");

        assertThat(repository.findAll()).contains(first, second);
    }

    @Test
    @DisplayName("findById returns the PII when it exists")
    void whenFindByIdAndPIIExistsThenPIIReturned() {
        var pii = savePII("repo-find");

        assertThat(repository.findById("repo-find")).contains(pii);
    }

    @Test
    @DisplayName("findById returns empty when the PII does not exist")
    void whenFindByIdAndPIIDoesNotExistThenEmptyReturned() {
        assertThat(repository.findById("repo-missing")).isEmpty();
    }

    @Test
    @DisplayName("existsById reflects whether the PII is stored")
    void whenExistsByIdThenPresenceReported() {
        savePII("repo-exists");

        assertThat(repository.existsById("repo-exists")).isTrue();
        assertThat(repository.existsById("repo-absent")).isFalse();
    }

    @Test
    @DisplayName("deleteById removes the PII")
    void whenDeleteByIdThenPIIRemoved() {
        savePII("repo-delete");

        repository.deleteById("repo-delete");

        assertThat(repository.existsById("repo-delete")).isFalse();
        assertThat(repository.findById("repo-delete")).isEmpty();
    }

    @Test
    @DisplayName("deleteById is a no-op for an unknown ID")
    void whenDeleteByIdAndPIIDoesNotExistThenNothingHappens() {
        repository.deleteById("repo-unknown");

        assertThat(repository.existsById("repo-unknown")).isFalse();
    }

}
