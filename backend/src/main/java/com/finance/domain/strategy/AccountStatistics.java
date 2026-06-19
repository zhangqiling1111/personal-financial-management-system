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
 * 按账户统计策略
 */
@Component
@RequiredArgsConstructor
public class AccountStatistics implements StatisticsStrategy {
    private final TransactionRepository transactionRepository;

    @Override
    public StatisticsResult execute(Long userId, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository
                .findByUserIdAndTransactionTimeBetween(userId, startDate.atStartOfDay(), 
                        endDate.atTime(23, 59, 59));

        Map<String, BigDecimal> accountMap = new HashMap<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            // 安全获取账户名称
            String accountName = "未知账户";
            if (transaction.getAccount() != null) {
                accountName = transaction.getAccount().getName();
            }
            BigDecimal amount = transaction.getAmount();

            if (transaction.getType() == Transaction.TransactionType.INCOME) {
                totalIncome = totalIncome.add(amount);
                accountMap.put(accountName, 
                        accountMap.getOrDefault(accountName, BigDecimal.ZERO).add(amount));
            } else {
                totalExpense = totalExpense.add(amount);
                accountMap.put(accountName, 
                        accountMap.getOrDefault(accountName, BigDecimal.ZERO).add(amount));
            }
        }

        StatisticsResult result = new StatisticsResult();
        result.setType("账户统计");
        result.setData(accountMap);
        result.setTotalIncome(totalIncome);
        result.setTotalExpense(totalExpense);
        result.setBalance(totalIncome.subtract(totalExpense));

        return result;
    }
}

