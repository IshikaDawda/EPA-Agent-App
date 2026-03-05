package com.epa.agent.m3.service;

import com.epa.agent.m3.client.ExternalServiceClient;
import com.epa.agent.m3.model.Transaction;
import com.epa.agent.m3.model.Transaction.TransactionType;
import com.epa.agent.m3.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ExternalServiceClient externalServiceClient;

    /**
     * Complex query with multiple database operations
     */
    public List<Transaction> getAllTransactions() {
        // Multiple database queries to simulate high latency
        List<Transaction> allTransactions = transactionRepository.findAll();

        // Additional processing
        for (Transaction t : allTransactions) {
            // Trigger lazy loading if any
            t.getTransactionRef();
        }

        return allTransactions;
    }

    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    /**
     * Heavy database query with joins and aggregations
     */
    public List<Transaction> getAccountTransactionsWithAnalysis(Long accountId) {
        // Multiple complex queries
        List<Transaction> transactions = transactionRepository.findByAccountIdOrderByTransactionDateDesc(accountId);

        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<Object[]> summary = transactionRepository.getTransactionSummary(
            accountId, thirtyDaysAgo, LocalDateTime.now());

        List<Object[]> categorySpending = transactionRepository.getSpendingByCategory(
            accountId, thirtyDaysAgo);

        // Additional processing to increase latency
        return transactions;
    }

    /**
     * Operation with external HTTP call
     */
    public Map<String, Object> getTransactionWithExternalData(Long id) {
        // Database query
        Transaction transaction = transactionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // External HTTP call (adds network latency)
        Map<String, Object> externalData = new HashMap<>();
        try {
            List<Map<String, Object>> posts = externalServiceClient.getPosts();
            if (!posts.isEmpty()) {
                externalData.put("external_posts", posts.subList(0, Math.min(5, posts.size())));
            }
        } catch (Exception e) {
            externalData.put("external_error", e.getMessage());
        }

        // Combine data
        Map<String, Object> result = new HashMap<>();
        result.put("transaction", transaction);
        result.put("external_data", externalData);

        return result;
    }

    @Transactional
    public Transaction createTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction updateTransaction(Long id, Transaction transactionDetails) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        transaction.setDescription(transactionDetails.getDescription());
        transaction.setAmount(transactionDetails.getAmount());
        transaction.setMerchantName(transactionDetails.getMerchantName());
        transaction.setMerchantCategory(transactionDetails.getMerchantCategory());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }

    /**
     * Heavy analytical query with aggregations
     */
    public Map<String, Object> getAccountAnalytics(Long accountId, int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        LocalDateTime endDate = LocalDateTime.now();

        // Multiple complex queries
        List<Transaction> transactions = transactionRepository.findAccountTransactionsBetweenDates(
            accountId, startDate, endDate);

        List<Object[]> summary = transactionRepository.getTransactionSummary(
            accountId, startDate, endDate);

        List<Object[]> dailySummary = transactionRepository.getDailyTransactionSummary(
            accountId, startDate, endDate);

        List<Object[]> categorySpending = transactionRepository.getSpendingByCategory(
            accountId, startDate);

        // Additional calculations
        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal totalDebits = BigDecimal.ZERO;
        for (Transaction t : transactions) {
            if (t.getTransactionType() == TransactionType.CREDIT) {
                totalCredits = totalCredits.add(t.getAmount());
            } else if (t.getTransactionType() == TransactionType.DEBIT) {
                totalDebits = totalDebits.add(t.getAmount());
            }
        }

        Map<String, Object> analytics = new HashMap<>();
        analytics.put("transaction_count", transactions.size());
        analytics.put("total_credits", totalCredits);
        analytics.put("total_debits", totalDebits);
        analytics.put("net_flow", totalCredits.subtract(totalDebits));
        analytics.put("summary_by_type", summary);
        analytics.put("daily_summary", dailySummary);
        analytics.put("category_spending", categorySpending);

        return analytics;
    }

    /**
     * Query with external service call
     */
    public Map<String, Object> getLargeTransactionsWithExternalValidation(BigDecimal threshold) {
        // Complex database query
        List<Transaction> largeDebits = transactionRepository.findLargeTransactionsByType(
            threshold, TransactionType.DEBIT);

        // External service calls
        Map<String, Object> result = new HashMap<>();
        result.put("large_transactions", largeDebits);

        try {
            List<Map<String, Object>> users = externalServiceClient.getUsers();
            result.put("external_users", users);
        } catch (Exception e) {
            result.put("external_error", e.getMessage());
        }

        return result;
    }

    public List<Object[]> getSpendingByCategory(Long accountId, int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        return transactionRepository.getSpendingByCategory(accountId, startDate);
    }
}
