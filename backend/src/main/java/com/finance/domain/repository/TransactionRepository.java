package com.finance.domain.repository;

import com.finance.domain.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @Query("SELECT t FROM Transaction t LEFT JOIN FETCH t.category WHERE t.user.id = :userId")
    List<Transaction> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT DISTINCT t FROM Transaction t LEFT JOIN FETCH t.category LEFT JOIN FETCH t.account WHERE t.user.id = :userId AND t.transactionTime BETWEEN :start AND :end")
    List<Transaction> findByUserIdAndTransactionTimeBetween(@Param("userId") Long userId, 
                                                             @Param("start") LocalDateTime start, 
                                                             @Param("end") LocalDateTime end);
    
    @Query("SELECT t FROM Transaction t LEFT JOIN FETCH t.category WHERE t.user.id = :userId AND t.category.id = :categoryId")
    List<Transaction> findByUserIdAndCategoryId(@Param("userId") Long userId, @Param("categoryId") Long categoryId);
    
    @Query("SELECT t FROM Transaction t LEFT JOIN FETCH t.category WHERE t.user.id = :userId AND t.account.id = :accountId")
    List<Transaction> findByUserIdAndAccountId(@Param("userId") Long userId, @Param("accountId") Long accountId);
    
    @Query("SELECT t FROM Transaction t LEFT JOIN FETCH t.category WHERE t.user.id = :userId AND t.transactionTime BETWEEN :start AND :end AND t.type = :type")
    List<Transaction> findByUserIdAndTimeRangeAndType(@Param("userId") Long userId, 
                                                        @Param("start") LocalDateTime start, 
                                                        @Param("end") LocalDateTime end,
                                                        @Param("type") Transaction.TransactionType type);
}

