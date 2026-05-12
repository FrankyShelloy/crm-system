package com.frankyshelloy.crm_system.controller;

import com.frankyshelloy.crm_system.dto.SellerDTO;
import com.frankyshelloy.crm_system.dto.TransactionDTO;
import com.frankyshelloy.crm_system.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public TransactionDTO create(@Valid @RequestBody TransactionDTO dto) {
        return transactionService.createTransaction(dto);
    }

    @GetMapping
    public List<TransactionDTO> getAll() {
        return transactionService.getAllTransactions();
    }

    @GetMapping("/seller/{sellerId}")
    public List<TransactionDTO> getBySeller(@PathVariable Long sellerId) {
        return transactionService.getTransactionsBySeller(sellerId);
    }

    @GetMapping("/seller/{sellerId}/sum")
    public BigDecimal getSum(
            @PathVariable Long sellerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return transactionService.getSumBySeller(sellerId, start, end);
    }

    @GetMapping("/best-seller")
    public SellerDTO getBest(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return transactionService.getMostProductiveSeller(start, end);
    }
    @GetMapping("/low-performance")
    public List<SellerDTO> getLowPerformance(
            @RequestParam BigDecimal limit,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return transactionService.getSellersWithSumLessThan(limit, start, end);
    }
    @GetMapping("/seller/{sellerId}/best-period")
    public String getBestPeriod(@PathVariable Long sellerId) {
        return transactionService.getBestPeriodForSeller(sellerId);
    }
    @GetMapping("/{id}")
    public TransactionDTO getById(@PathVariable Long id) {
        return transactionService.getTransactionById(id);
    }
}