package com.frankyshelloy.crm_system.repository;

import com.frankyshelloy.crm_system.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findAllBySellerId(Long sellerId);
    List<Transaction> findAllByTransactionDateBetween(LocalDateTime start, LocalDateTime end);
    List<Transaction> findAllBySellerIdAndTransactionDateBetween(Long sellerId, LocalDateTime start, LocalDateTime end);
}