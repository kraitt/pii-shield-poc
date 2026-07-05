package com.pii.shieldservice.domain;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PIIServiceTest {

    private static final String PII_ID = "pii-001";

    @Mock
    private PIIRepository piiRepository;

    @InjectMocks
    private PIIService piiService;

    private PII buildPII(String id) {
        return new PII(id, "4111111111111111", "12345678", "12-34-56", "65-43-21");
    }

    @Test
    @DisplayName("viewPIIList returns all PII from the repository")
    void whenViewPIIListThenAllPIIReturned() {
        var expected = List.of(buildPII("pii-001"), buildPII("pii-002"));
        when(piiRepository.findAll()).thenReturn(expected);

        Iterable<PII> actual = piiService.viewPIIList();

        assertThat(actual).containsExactlyElementsOf(expected);
        verify(piiRepository).findAll();
    }

    @Test
    @DisplayName("viewPIIList returns an empty result when the repository is empty")
    void whenViewPIIListAndRepositoryEmptyThenEmptyReturned() {
        when(piiRepository.findAll()).thenReturn(List.of());

        assertThat(piiService.viewPIIList()).isEmpty();
    }

    @Test
    @DisplayName("viewPIIDetails returns the PII when it exists")
    void whenViewPIIDetailsAndPIIExistsThenPIIReturned() {
        var pii = buildPII(PII_ID);
        when(piiRepository.findById(PII_ID)).thenReturn(Optional.of(pii));

        assertThat(piiService.viewPIIDetails(PII_ID)).isEqualTo(pii);
    }

    @Test
    @DisplayName("viewPIIDetails throws PIINotFoundException when the PII does not exist")
    void whenViewPIIDetailsAndPIIDoesNotExistThenThrows() {
        when(piiRepository.findById(PII_ID)).thenReturn(Optional.empty());

        assertThatExceptionOfType(PIINotFoundException.class)
                .isThrownBy(() -> piiService.viewPIIDetails(PII_ID))
                .withMessage("The PII with ID " + PII_ID + " was not found.");
    }

    @Test
    @DisplayName("addPII saves and returns the PII when it does not already exist")
    void whenAddPIIAndPIIDoesNotExistThenPIISaved() {
        var pii = buildPII(PII_ID);
        when(piiRepository.existsById(PII_ID)).thenReturn(false);
        when(piiRepository.save(pii)).thenReturn(pii);

        assertThat(piiService.addPII(pii)).isEqualTo(pii);
        verify(piiRepository).save(pii);
    }

    @Test
    @DisplayName("addPII throws PIIAlreadyExistsException and does not save when the PII already exists")
    void whenAddPIIAndPIIAlreadyExistsThenThrows() {
        var pii = buildPII(PII_ID);
        when(piiRepository.existsById(PII_ID)).thenReturn(true);

        assertThatExceptionOfType(PIIAlreadyExistsException.class)
                .isThrownBy(() -> piiService.addPII(pii))
                .withMessage("A PII with ID " + PII_ID + " already exists.");
        verify(piiRepository, never()).save(any());
    }

    @Test
    @DisplayName("removePII delegates deletion to the repository")
    void whenRemovePIIThenRepositoryDeleteCalled() {
        piiService.removePII(PII_ID);

        verify(piiRepository).deleteById(PII_ID);
    }

    @Test
    @DisplayName("editPII updates the existing PII, keeping the existing ID")
    void whenEditPIIAndPIIExistsThenPIIUpdated() {
        var existing = buildPII(PII_ID);
        var update = new PII("different-id", "5105105105105100", "87654321", "65 43 21", "12 34 56");
        when(piiRepository.findById(PII_ID)).thenReturn(Optional.of(existing));
        when(piiRepository.save(any(PII.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PII result = piiService.editPII(PII_ID, update);

        var captor = ArgumentCaptor.forClass(PII.class);
        verify(piiRepository).save(captor.capture());
        PII saved = captor.getValue();
        assertThat(saved.id()).isEqualTo(PII_ID);
        assertThat(saved.cardNumber()).isEqualTo(update.cardNumber());
        assertThat(saved.accountNumber()).isEqualTo(update.accountNumber());
        assertThat(saved.sortCode()).isEqualTo(update.sortCode());
        assertThat(saved.policyNumber()).isEqualTo(update.policyNumber());
        assertThat(result).isEqualTo(saved);
    }

    @Test
    @DisplayName("editPII adds the PII when it does not exist")
    void whenEditPIIAndPIIDoesNotExistThenPIIAdded() {
        var pii = buildPII(PII_ID);
        when(piiRepository.findById(PII_ID)).thenReturn(Optional.empty());
        when(piiRepository.existsById(PII_ID)).thenReturn(false);
        when(piiRepository.save(pii)).thenReturn(pii);

        assertThat(piiService.editPII(PII_ID, pii)).isEqualTo(pii);
        verify(piiRepository).save(pii);
    }

}
