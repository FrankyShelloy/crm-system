package com.frankyshelloy.crm_system.service;

import com.frankyshelloy.crm_system.dto.SellerDTO;
import com.frankyshelloy.crm_system.dto.TransactionDTO;
import com.frankyshelloy.crm_system.entity.Seller;
import com.frankyshelloy.crm_system.entity.Transaction;
import com.frankyshelloy.crm_system.repository.SellerRepository;
import com.frankyshelloy.crm_system.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final SellerRepository sellerRepository;

    public TransactionService(TransactionRepository transactionRepository, SellerRepository sellerRepository) {
        this.transactionRepository = transactionRepository;
        this.sellerRepository = sellerRepository;
    }

    public TransactionDTO createTransaction(TransactionDTO dto) {
        Seller seller = sellerRepository.findById(dto.getSellerId())
                .orElseThrow(() -> new NoSuchElementException("Seller not found with id: " + dto.getSellerId()));

        Transaction transaction = new Transaction();
        transaction.setSeller(seller);
        transaction.setAmount(dto.getAmount());
        transaction.setPaymentType(dto.getPaymentType());
        transaction.setTransactionDate(LocalDateTime.now());

        Transaction saved = transactionRepository.save(transaction);
        return mapToDTO(saved);
    }

    public List<TransactionDTO> getAllTransactions() {
        List<Transaction> transactions = transactionRepository.findAll();
        List<TransactionDTO> dtos = new ArrayList<>();
        for (Transaction t : transactions) {
            dtos.add(mapToDTO(t));
        }
        return dtos;
    }

    public List<TransactionDTO> getTransactionsBySeller(Long sellerId) {
        List<Transaction> transactions = transactionRepository.findAllBySellerId(sellerId);
        List<TransactionDTO> dtos = new ArrayList<>();
        for (Transaction t : transactions) {
            dtos.add(mapToDTO(t));
        }
        return dtos;
    }

    private TransactionDTO mapToDTO(Transaction t) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(t.getId());
        dto.setSellerId(t.getSeller().getId());
        dto.setAmount(t.getAmount());
        dto.setPaymentType(t.getPaymentType());
        dto.setTransactionDate(t.getTransactionDate());
        return dto;
    }
    public BigDecimal getSumBySeller(Long sellerId, LocalDateTime start, LocalDateTime end) {
        List<Transaction> transactions = transactionRepository.findAllBySellerId(sellerId);
        BigDecimal sum = BigDecimal.ZERO;

        for (Transaction t : transactions) {
            if (t.getTransactionDate().isAfter(start) && t.getTransactionDate().isBefore(end)) {
                sum = sum.add(t.getAmount());
            }
        }
        return sum;
    }

    public SellerDTO getMostProductiveSeller(LocalDateTime start, LocalDateTime end) {
        List<Seller> sellers = sellerRepository.findAll();
        Seller bestSeller = null;
        BigDecimal maxAmount = BigDecimal.ZERO;

        for (Seller seller : sellers) {
            BigDecimal currentSum = getSumBySeller(seller.getId(), start, end);
            if (currentSum.compareTo(maxAmount) > 0) {
                maxAmount = currentSum;
                bestSeller = seller;
            }
        }

        if (bestSeller == null) {
            throw new NoSuchElementException("No transactions found for this period");
        }

        SellerDTO dto = new SellerDTO();
        dto.setId(bestSeller.getId());
        dto.setName(bestSeller.getName());
        dto.setContactInfo(bestSeller.getContactInfo());
        dto.setRegistrationDate(bestSeller.getRegistrationDate());
        return dto;
    }

    public List<SellerDTO> getSellersWithSumLessThan(BigDecimal limit, LocalDateTime start, LocalDateTime end) {
        List<Seller> allSellers = sellerRepository.findAll();
        List<SellerDTO> result = new ArrayList<>();

        for (Seller seller : allSellers) {
            BigDecimal total = getSumBySeller(seller.getId(), start, end);
            if (total.compareTo(limit) < 0) {
                SellerDTO dto = new SellerDTO();
                dto.setId(seller.getId());
                dto.setName(seller.getName());
                dto.setContactInfo(seller.getContactInfo());
                dto.setRegistrationDate(seller.getRegistrationDate());
                result.add(dto);
            }
        }
        return result;
    }
    public String getBestPeriodForSeller(Long sellerId) {
        List<Transaction> transactions = transactionRepository.findAllBySellerId(sellerId);
        if (transactions.isEmpty()) {
            return "No transactions found";
        }

        transactions.sort((t1, t2) -> t1.getTransactionDate().compareTo(t2.getTransactionDate()));
        int maxCount = 0;
        LocalDateTime bestStart = transactions.get(0).getTransactionDate();
        LocalDateTime bestEnd = transactions.get(transactions.size() - 1).getTransactionDate();

        for (int i = 0; i < transactions.size(); i++) {
            for (int j = i; j < transactions.size(); j++) {
                int currentCount = j - i + 1;

                if (currentCount > maxCount) {
                    maxCount = currentCount;
                    bestStart = transactions.get(i).getTransactionDate();
                    bestEnd = transactions.get(j).getTransactionDate();
                }
            }
        }

        return "Best period: from " + bestStart + " to " + bestEnd + " (Total: " + maxCount + " transactions)";
    }

    public SellerDTO getBestSeller(LocalDateTime start, LocalDateTime end) {
        List<Transaction> transactions = transactionRepository.findAllByTransactionDateBetween(start, end);

        return transactions.stream()
                .max((t1, t2) -> t1.getAmount().compareTo(t2.getAmount()))
                .map(t -> {
                    Seller s = t.getSeller();
                    SellerDTO dto = new SellerDTO();
                    dto.setId(s.getId());
                    dto.setName(s.getName());
                    dto.setContactInfo(s.getContactInfo());
                    dto.setRegistrationDate(s.getRegistrationDate());
                    return dto;
                })
                .orElseThrow(() -> new NoSuchElementException("No transactions found in this period"));
    }
    public TransactionDTO getTransactionById(Long id) {
        return transactionRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new NoSuchElementException("Transaction not found with id: " + id));
    }
}