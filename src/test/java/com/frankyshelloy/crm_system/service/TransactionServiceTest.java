package com.frankyshelloy.crm_system.service;

import com.frankyshelloy.crm_system.entity.Seller;
import com.frankyshelloy.crm_system.entity.Transaction;
import com.frankyshelloy.crm_system.repository.SellerRepository;
import com.frankyshelloy.crm_system.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.frankyshelloy.crm_system.dto.TransactionDTO;
import com.frankyshelloy.crm_system.dto.SellerDTO;
import com.frankyshelloy.crm_system.entity.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetSumBySeller_Calculation() {
        Long sellerId = 1L;
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(1);

        Seller seller = new Seller();
        seller.setId(sellerId);

        Transaction t1 = new Transaction();
        t1.setSeller(seller);
        t1.setAmount(new BigDecimal("100.00"));
        t1.setTransactionDate(LocalDateTime.now());

        Transaction t2 = new Transaction();
        t2.setSeller(seller);
        t2.setAmount(new BigDecimal("250.50"));
        t2.setTransactionDate(LocalDateTime.now());

        when(transactionRepository.findAllBySellerId(sellerId)).thenReturn(Arrays.asList(t1, t2));
        BigDecimal result = transactionService.getSumBySeller(sellerId, start, end);
        assertEquals(new BigDecimal("350.50"), result);
    }

    @Test
    void testBestPeriod_Logic() {
        Long sellerId = 1L;
        Seller seller = new Seller();
        seller.setId(sellerId);

        Transaction t1 = new Transaction();
        t1.setSeller(seller);
        t1.setTransactionDate(LocalDateTime.of(2026, 5, 1, 10, 0));

        Transaction t2 = new Transaction();
        t2.setSeller(seller);
        t2.setTransactionDate(LocalDateTime.of(2026, 5, 1, 10, 30));

        when(transactionRepository.findAllBySellerId(sellerId)).thenReturn(Arrays.asList(t1, t2));

        String result = transactionService.getBestPeriodForSeller(sellerId);

        assertTrue(result.contains("Total: 2"));
    }
    @Test
    void testGetBestSeller_NoTransactions() {
        when(transactionRepository.findAllByTransactionDateBetween(any(), any()))
                .thenReturn(Collections.emptyList());
        assertThrows(NoSuchElementException.class, () ->
                transactionService.getBestSeller(LocalDateTime.now().minusDays(1), LocalDateTime.now())
        );
    }

    @Test
    void testCreateTransaction_Success() {
        Long sellerId = 1L;
        TransactionDTO dto = new TransactionDTO();
        dto.setSellerId(sellerId);
        dto.setAmount(new BigDecimal("1500.00"));
        dto.setPaymentType(PaymentType.CARD);

        Seller seller = new Seller();
        seller.setId(sellerId);

        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setSeller(seller);
        transaction.setAmount(new BigDecimal("1500.00"));
        transaction.setPaymentType(PaymentType.CARD);

        when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

        TransactionDTO result = transactionService.createTransaction(dto);

        assertNotNull(result.getId());
        assertEquals(new BigDecimal("1500.00"), result.getAmount());
        assertEquals(PaymentType.CARD, result.getPaymentType());
    }

    @Test
    void testGetMostProductiveSeller() {
        LocalDateTime start = LocalDateTime.now().minusMonths(1);
        LocalDateTime end = LocalDateTime.now();

        Seller seller1 = new Seller();
        seller1.setId(1L);
        seller1.setName("Top Seller");
        seller1.setContactInfo("top@email.com");

        Seller seller2 = new Seller();
        seller2.setId(2L);
        seller2.setName("Regular Seller");
        seller2.setContactInfo("regular@email.com");

        Transaction t1 = new Transaction();
        t1.setSeller(seller1);
        t1.setAmount(new BigDecimal("10000.00"));
        t1.setTransactionDate(LocalDateTime.now().minusWeeks(1));

        Transaction t2 = new Transaction();
        t2.setSeller(seller2);
        t2.setAmount(new BigDecimal("2000.00"));
        t2.setTransactionDate(LocalDateTime.now().minusWeeks(1));

        when(sellerRepository.findAll()).thenReturn(Arrays.asList(seller1, seller2));
        when(transactionRepository.findAllBySellerId(1L)).thenReturn(Arrays.asList(t1));
        when(transactionRepository.findAllBySellerId(2L)).thenReturn(Arrays.asList(t2));

        SellerDTO result = transactionService.getMostProductiveSeller(start, end);

        assertEquals(1L, result.getId());
        assertEquals("Top Seller", result.getName());
    }

    @Test
    void testGetSellersWithSumLessThan() {
        LocalDateTime start = LocalDateTime.now().minusMonths(1);
        LocalDateTime end = LocalDateTime.now();
        BigDecimal limit = new BigDecimal("5000.00");

        Seller seller1 = new Seller();
        seller1.setId(1L);
        seller1.setName("Low Performer");
        seller1.setContactInfo("low@email.com");

        Seller seller2 = new Seller();
        seller2.setId(2L);
        seller2.setName("High Performer");
        seller2.setContactInfo("high@email.com");

        Transaction t1 = new Transaction();
        t1.setSeller(seller1);
        t1.setAmount(new BigDecimal("2000.00"));
        t1.setTransactionDate(LocalDateTime.now().minusWeeks(1));

        Transaction t2 = new Transaction();
        t2.setSeller(seller2);
        t2.setAmount(new BigDecimal("8000.00"));
        t2.setTransactionDate(LocalDateTime.now().minusWeeks(1));

        when(sellerRepository.findAll()).thenReturn(Arrays.asList(seller1, seller2));
        when(transactionRepository.findAllBySellerId(1L)).thenReturn(Arrays.asList(t1));
        when(transactionRepository.findAllBySellerId(2L)).thenReturn(Arrays.asList(t2));

        List<SellerDTO> result = transactionService.getSellersWithSumLessThan(limit, start, end);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }
}