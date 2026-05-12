package com.frankyshelloy.crm_system.controller;

import com.frankyshelloy.crm_system.dto.TransactionDTO;
import com.frankyshelloy.crm_system.entity.PaymentType;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import com.frankyshelloy.crm_system.service.TransactionService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @Test
    void testGetBestSellerEndpoint() throws Exception {
        mockMvc.perform(get("/api/transactions/best-seller")
                        .param("start", "2026-05-01T00:00:00")
                        .param("end", "2026-05-31T23:59:59"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetSellerSumEndpoint() throws Exception {
        mockMvc.perform(get("/api/transactions/seller/1/sum")
                        .param("start", "2026-05-01T00:00:00")
                        .param("end", "2026-05-31T23:59:59"))
                .andExpect(status().isOk());
    }
    @Test
    void testCreateTransactionEndpoint() throws Exception {
        String json = """
        {
            "sellerId": 1,
            "amount": 100.00,
            "paymentType": "CASH"
        }
        """;

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/transactions")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }
    @Test
    void testCreateTransaction_NegativeAmount() throws Exception {
        String invalidTransactionJson = """
        {
            "sellerId": 1,
            "amount": -100.0,
            "paymentType": "CASH",
            "transactionDate": "2026-05-11T10:00:00"
        }
        """;

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidTransactionJson))
                .andExpect(status().isBadRequest());
    }
    @Test
    void testGetTransactionById_Success() throws Exception {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(1L);
        dto.setAmount(new BigDecimal("500.00"));
        dto.setPaymentType(PaymentType.CARD);

        when(transactionService.getTransactionById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.amount").value(500.00))
                .andExpect(jsonPath("$.paymentType").value("CARD"));
    }

    @Test
    void testGetAllTransactions() throws Exception {
        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetTransactionsBySeller() throws Exception {
        mockMvc.perform(get("/api/transactions/seller/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetBestPeriod() throws Exception {
        mockMvc.perform(get("/api/transactions/seller/1/best-period"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetLowPerformanceSellers() throws Exception {
        mockMvc.perform(get("/api/transactions/low-performance")
                        .param("limit", "5000")
                        .param("start", "2026-05-01T00:00:00")
                        .param("end", "2026-05-31T23:59:59"))
                .andExpect(status().isOk());
    }
}