package com.finance.domain.strategy;

import com.finance.application.dto.StatisticsResult;
import com.finance.domain.model.Transaction;
import com.finance.domain.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 按分类统计策略
 */
@Component
@RequiredArgsConstructor
public class CategoryStatistics implements StatisticsStrategy {
    private final TransactionRepository transactionRepository;

    @Override
    public StatisticsResult execute(Long userId, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository
                .findByUserIdAndTransactionTimeBetween(userId, startDate.atStartOfDay(), 
                        endDate.atTime(23, 59, 59));

        Map<String, BigDecimal> categoryMap = new HashMap<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            // 安全获取分类名称
            String categoryName = "未知分类";
            if (transaction.getCategory() != null) {
                categoryName = transaction.getCategory().getName();
            }
            BigDecimal amount = transaction.getAmount();

            if (transaction.getType() == Transaction.TransactionType.INCOME) {
                totalIncome = totalIncome.add(amount);
                categoryMap.put(categoryName, 
                        categoryMap.getOrDefault(categoryName, BigDecimal.ZERO).add(amount));
            } else {
                totalExpense = totalExpense.add(amount);
                categoryMap.put(categoryName, 
                        categoryMap.getOrDefault(categoryName, BigDecimal.ZERO).add(amount));
            }
        }

        StatisticsResult result = new StatisticsResult();
        result.setType("分类统计");
        result.setData(categoryMap);
        result.setTotalIncome(totalIncome);
        result.setTotalExpense(totalExpense);
        result.setBalance(totalIncome.subtract(totalExpense));

        return result;
    }
}

