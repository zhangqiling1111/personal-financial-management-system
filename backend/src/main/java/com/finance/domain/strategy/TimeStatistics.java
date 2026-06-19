package com.finance.domain.strategy;

import com.finance.application.dto.StatisticsResult;
import com.finance.domain.model.Transaction;
import com.finance.domain.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 按时间统计策略
 */
@Component
@RequiredArgsConstructor
public class TimeStatistics implements StatisticsStrategy {
    private final TransactionRepository transactionRepository;

    @Override
    public StatisticsResult execute(Long userId, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository
                .findByUserIdAndTransactionTimeBetween(userId, startDate.atStartOfDay(), 
                        endDate.atTime(23, 59, 59));

        Map<String, BigDecimal> timeMap = new HashMap<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (Transaction transaction : transactions) {
            String timeKey = transaction.getTransactionTime().format(formatter);
            BigDecimal amount = transaction.getAmount();

            if (transaction.getType() == Transaction.TransactionType.INCOME) {
                totalIncome = totalIncome.add(amount);
                timeMap.put(timeKey, 
                        timeMap.getOrDefault(timeKey, BigDecimal.ZERO).add(amount));
            } else {
                totalExpense = totalExpense.add(amount);
                timeMap.put(timeKey, 
                        timeMap.getOrDefault(timeKey, BigDecimal.ZERO).add(amount));
            }
        }

        StatisticsResult result = new StatisticsResult();
        result.setType("时间统计");
        result.setData(timeMap);
        result.setTotalIncome(totalIncome);
        result.setTotalExpense(totalExpense);
        result.setBalance(totalIncome.subtract(totalExpense));

        return result;
    }
}

