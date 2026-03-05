package com.epa.agent.m3.controller;

import com.epa.agent.m3.model.Transaction;
import com.epa.agent.m3.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    /**
     * Simple endpoint
     */
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable Long id) {
        return transactionService.getTransactionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Heavy database operation endpoint
     */
    @GetMapping("/account/{accountId}/analysis")
    public ResponseEntity<List<Transaction>> getAccountTransactionsWithAnalysis(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.getAccountTransactionsWithAnalysis(accountId));
    }

    /**
     * Endpoint with external HTTP call (high latency)
     */
    @GetMapping("/{id}/with-external-data")
    public ResponseEntity<Map<String, Object>> getTransactionWithExternalData(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getTransactionWithExternalData(id));
    }

    /**
     * Complex analytics endpoint with multiple database queries
     */
    @GetMapping("/account/{accountId}/analytics")
    public ResponseEntity<Map<String, Object>> getAccountAnalytics(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(transactionService.getAccountAnalytics(accountId, days));
    }

    /**
     * Heavy query with external service call
     */
    @GetMapping("/large-transactions")
    public ResponseEntity<Map<String, Object>> getLargeTransactionsWithExternalValidation(
            @RequestParam(defaultValue = "1000") BigDecimal threshold) {
        return ResponseEntity.ok(transactionService.getLargeTransactionsWithExternalValidation(threshold));
    }

    /**
     * Category spending analysis
     */
    @GetMapping("/account/{accountId}/spending-by-category")
    public ResponseEntity<List<Object[]>> getSpendingByCategory(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(transactionService.getSpendingByCategory(accountId, days));
    }

    @PostMapping
    public ResponseEntity<Transaction> createTransaction(@RequestBody Transaction transaction) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.createTransaction(transaction));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Transaction> updateTransaction(@PathVariable Long id, @RequestBody Transaction transaction) {
        try {
            return ResponseEntity.ok(transactionService.updateTransaction(id, transaction));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Service M3 is healthy - Database-heavy operations active");
    }
}
