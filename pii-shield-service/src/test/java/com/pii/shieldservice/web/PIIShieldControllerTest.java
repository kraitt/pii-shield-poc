package com.pii.shieldservice.web;

import java.util.List;

import com.pii.shieldservice.domain.PII;
import com.pii.shieldservice.domain.PIIAlreadyExistsException;
import com.pii.shieldservice.domain.PIINotFoundException;
import com.pii.shieldservice.domain.PIIService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PIIShieldController.class)
class PIIShieldControllerTest {

    private static final String PII_ID = "pii-001";

    private static final String VALID_PII_JSON = """
            {
                "id": "pii-001",
                "cardNumber": "4111111111111111",
                "accountNumber": "12345678",
                "sortCode": "12-34-56",
                "policyNumber": "65-43-21"
            }
            """;

    private static final String INVALID_PII_JSON = """
            {
                "id": "",
                "cardNumber": "not-a-card",
                "accountNumber": "123",
                "sortCode": "bad",
                "policyNumber": "bad"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PIIService piiService;

    private PII buildPII(String id) {
        return new PII(id, "4111111111111111", "12345678", "12-34-56", "65-43-21");
    }

    @Test
    @DisplayName("GET /pii returns 200 with the full PII list")
    void whenGetAllPIIThenListReturned() throws Exception {
        when(piiService.viewPIIList()).thenReturn(List.of(buildPII("pii-001"), buildPII("pii-002")));

        mockMvc.perform(get("/pii"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("pii-001"))
                .andExpect(jsonPath("$[1].id").value("pii-002"));
    }

    @Test
    @DisplayName("GET /pii returns 200 with an empty list when no PII is stored")
    void whenGetAllPIIAndNoneExistThenEmptyListReturned() throws Exception {
        when(piiService.viewPIIList()).thenReturn(List.of());

        mockMvc.perform(get("/pii"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("GET /pii/{id} returns 200 with the PII when it exists")
    void whenGetPIIByIdAndPIIExistsThenPIIReturned() throws Exception {
        when(piiService.viewPIIDetails(PII_ID)).thenReturn(buildPII(PII_ID));

        mockMvc.perform(get("/pii/{id}", PII_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PII_ID))
                .andExpect(jsonPath("$.cardNumber").value("4111111111111111"))
                .andExpect(jsonPath("$.accountNumber").value("12345678"))
                .andExpect(jsonPath("$.sortCode").value("12-34-56"))
                .andExpect(jsonPath("$.policyNumber").value("65-43-21"));
    }

    @Test
    @DisplayName("GET /pii/{id} returns 404 when the PII does not exist")
    void whenGetPIIByIdAndPIIDoesNotExistThenNotFoundReturned() throws Exception {
        when(piiService.viewPIIDetails(PII_ID)).thenThrow(new PIINotFoundException(PII_ID));

        mockMvc.perform(get("/pii/{id}", PII_ID))
                .andExpect(status().isNotFound())
                .andExpect(content().string("The PII with ID " + PII_ID + " was not found."));
    }

    @Test
    @DisplayName("POST /pii returns 201 with the created PII")
    void whenPostValidPIIThenCreatedReturned() throws Exception {
        var pii = buildPII(PII_ID);
        when(piiService.addPII(pii)).thenReturn(pii);

        mockMvc.perform(post("/pii")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PII_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(PII_ID))
                .andExpect(jsonPath("$.cardNumber").value("4111111111111111"));

        verify(piiService).addPII(pii);
    }

    @Test
    @DisplayName("POST /pii returns 422 when the PII already exists")
    void whenPostPIIAndPIIAlreadyExistsThenUnprocessableEntityReturned() throws Exception {
        when(piiService.addPII(any(PII.class))).thenThrow(new PIIAlreadyExistsException(PII_ID));

        mockMvc.perform(post("/pii")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PII_JSON))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("A PII with ID " + PII_ID + " already exists."));
    }

    @Test
    @DisplayName("POST /pii returns 400 with a field error map when the payload is invalid")
    void whenPostInvalidPIIThenBadRequestWithFieldErrorsReturned() throws Exception {
        mockMvc.perform(post("/pii")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INVALID_PII_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.id").value("The PII ID must be defined."))
                .andExpect(jsonPath("$.cardNumber").value("The card number must be a valid format."))
                .andExpect(jsonPath("$.sortCode").value("The sort code must be a valid format."));
    }

    @Test
    @DisplayName("PUT /pii/{id} returns 200 with the updated PII")
    void whenPutValidPIIThenUpdatedPIIReturned() throws Exception {
        var pii = buildPII(PII_ID);
        when(piiService.editPII(eq(PII_ID), any(PII.class))).thenReturn(pii);

        mockMvc.perform(put("/pii/{id}", PII_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PII_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PII_ID));

        verify(piiService).editPII(PII_ID, pii);
    }

    @Test
    @DisplayName("PUT /pii/{id} returns 400 when the payload is invalid")
    void whenPutInvalidPIIThenBadRequestReturned() throws Exception {
        mockMvc.perform(put("/pii/{id}", PII_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INVALID_PII_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /pii/{id} returns 204 and delegates to the service")
    void whenDeletePIIThenNoContentReturned() throws Exception {
        mockMvc.perform(delete("/pii/{id}", PII_ID))
                .andExpect(status().isNoContent());

        verify(piiService).removePII(PII_ID);
    }

}
