package com.finance.application.service;

import com.finance.domain.model.Account;
import com.finance.domain.model.Category;
import com.finance.domain.model.Transaction;
import com.finance.domain.model.User;
import com.finance.domain.repository.AccountRepository;
import com.finance.domain.repository.CategoryRepository;
import com.finance.domain.repository.TransactionRepository;
import com.finance.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 收支服务
 */
@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    /**
     * 创建收支记录
     */
    @Transactional
    public Transaction createTransaction(Long userId, Transaction.TransactionType type, 
                                         BigDecimal amount, LocalDateTime transactionTime,
                                         Long accountId, Long categoryId, String remark) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账户不存在"));
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        // 先更新账户余额
        BigDecimal currentBalance = account.getBalance();
        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }
        
        if (type == Transaction.TransactionType.INCOME) {
            account.setBalance(currentBalance.add(amount));
        } else {
            account.setBalance(currentBalance.subtract(amount));
        }
        accountRepository.save(account);

        // 再创建交易记录
        Transaction transaction = new Transaction();
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setTransactionTime(transactionTime);
        transaction.setAccount(account);
        transaction.setCategory(category);
        transaction.setRemark(remark);
        transaction.setUser(user);

        return transactionRepository.save(transaction);
    }

    /**
     * 更新收支记录
     */
    @Transactional
    public Transaction updateTransaction(Long transactionId, BigDecimal amount, 
                                         LocalDateTime transactionTime, Long accountId, Long categoryId, String remark) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        // 回滚原账户的原金额
        Account oldAccount = transaction.getAccount();
        BigDecimal oldAmount = transaction.getAmount();
        if (transaction.getType() == Transaction.TransactionType.INCOME) {
            oldAccount.setBalance(oldAccount.getBalance().subtract(oldAmount));
        } else {
            oldAccount.setBalance(oldAccount.getBalance().add(oldAmount));
        }
        accountRepository.save(oldAccount);

        // 如果账户变更，使用新账户；否则继续使用原账户
        Account newAccount = oldAccount;
        if (accountId != null && !accountId.equals(oldAccount.getId())) {
            newAccount = accountRepository.findById(accountId)
                    .orElseThrow(() -> new RuntimeException("账户不存在"));
        }

        // 应用新金额到新账户
        BigDecimal currentBalance = newAccount.getBalance();
        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }
        if (transaction.getType() == Transaction.TransactionType.INCOME) {
            newAccount.setBalance(currentBalance.add(amount));
        } else {
            newAccount.setBalance(currentBalance.subtract(amount));
        }
        accountRepository.save(newAccount);

        transaction.setAmount(amount);
        transaction.setTransactionTime(transactionTime);
        transaction.setAccount(newAccount);
        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            transaction.setCategory(category);
        }
        if (remark != null) {
            transaction.setRemark(remark);
        }

        return transactionRepository.save(transaction);
    }

    /**
     * 删除收支记录
     */
    @Transactional
    public void deleteTransaction(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        // 回滚账户余额
        Account account = transaction.getAccount();
        BigDecimal amount = transaction.getAmount();
        if (transaction.getType() == Transaction.TransactionType.INCOME) {
            account.setBalance(account.getBalance().subtract(amount));
        } else {
            account.setBalance(account.getBalance().add(amount));
        }
        accountRepository.save(account);

        transactionRepository.delete(transaction);
    }

    /**
     * 查询用户收支记录
     */
    @Transactional(readOnly = true)
    public List<Transaction> getUserTransactions(Long userId) {
        return transactionRepository.findByUserId(userId);
    }

    /**
     * 按时间范围查询
     */
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByTimeRange(Long userId, LocalDateTime start, LocalDateTime end) {
        return transactionRepository.findByUserIdAndTransactionTimeBetween(userId, start, end);
    }
}

