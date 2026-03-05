package com.epa.agent.m3.repository;

import com.epa.agent.m3.model.Transaction;
import com.epa.agent.m3.model.Transaction.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountId(Long accountId);

    List<Transaction> findByAccountIdOrderByTransactionDateDesc(Long accountId);

    @Query("SELECT t FROM Transaction t WHERE t.accountId = :accountId " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.transactionDate DESC")
    List<Transaction> findAccountTransactionsBetweenDates(
        @Param("accountId") Long accountId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);

    @Query("SELECT t.transactionType, COUNT(t), SUM(t.amount) FROM Transaction t " +
           "WHERE t.accountId = :accountId " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate " +
           "GROUP BY t.transactionType")
    List<Object[]> getTransactionSummary(
        @Param("accountId") Long accountId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);

    @Query("SELECT t FROM Transaction t WHERE t.amount > :threshold " +
           "AND t.transactionType = :type " +
           "ORDER BY t.amount DESC")
    List<Transaction> findLargeTransactionsByType(
        @Param("threshold") BigDecimal threshold,
        @Param("type") TransactionType type);

    @Query("SELECT t.merchantCategory, COUNT(t), SUM(t.amount) FROM Transaction t " +
           "WHERE t.accountId = :accountId " +
           "AND t.merchantCategory IS NOT NULL " +
           "AND t.transactionDate > :date " +
           "GROUP BY t.merchantCategory " +
           "ORDER BY SUM(t.amount) DESC")
    List<Object[]> getSpendingByCategory(
        @Param("accountId") Long accountId,
        @Param("date") LocalDateTime date);

    @Query("SELECT FUNCTION('DATE', t.transactionDate) as date, " +
           "SUM(CASE WHEN t.transactionType = 'CREDIT' THEN t.amount ELSE 0 END) as credits, " +
           "SUM(CASE WHEN t.transactionType = 'DEBIT' THEN t.amount ELSE 0 END) as debits " +
           "FROM Transaction t " +
           "WHERE t.accountId = :accountId " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate " +
           "GROUP BY FUNCTION('DATE', t.transactionDate) " +
           "ORDER BY date DESC")
    List<Object[]> getDailyTransactionSummary(
        @Param("accountId") Long accountId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);
}
