package com.finance.application.service;

import com.finance.domain.factory.AccountFactory;
import com.finance.domain.model.Account;
import com.finance.domain.model.User;
import com.finance.domain.repository.AccountRepository;
import com.finance.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 账户服务
 */
@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AccountFactory accountFactory;

    /**
     * 创建账户
     */
    @Transactional
    public Account createAccount(Long userId, Account.AccountType type, String name, 
                                 String bankName, String cardNumber) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Account account = accountFactory.createAccount(type, name, user, bankName, cardNumber);
        return accountRepository.save(account);
    }

    /**
     * 更新账户信息
     */
    @Transactional
    public Account updateAccount(Long accountId, String name, String bankName, String remark) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账户不存在"));

        account.setName(name);
        if (bankName != null) {
            account.setBankName(bankName);
        }
        if (remark != null) {
            account.setRemark(remark);
        }

        return accountRepository.save(account);
    }

    /**
     * 更新账户余额
     */
    @Transactional
    public Account updateBalance(Long accountId, BigDecimal balance) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账户不存在"));

        account.setBalance(balance);
        return accountRepository.save(account);
    }

    /**
     * 冻结账户
     */
    @Transactional
    public Account freezeAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账户不存在"));

        account.setStatus(Account.AccountStatus.FROZEN);
        return accountRepository.save(account);
    }

    /**
     * 解冻账户
     */
    @Transactional
    public Account unfreezeAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账户不存在"));

        account.setStatus(Account.AccountStatus.ACTIVE);
        return accountRepository.save(account);
    }

    /**
     * 注销账户
     */
    @Transactional
    public Account closeAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账户不存在"));

        account.setStatus(Account.AccountStatus.CLOSED);
        return accountRepository.save(account);
    }

    /**
     * 获取用户所有账户
     */
    @Transactional(readOnly = true)
    public List<Account> getUserAccounts(Long userId) {
        return accountRepository.findByUserId(userId);
    }

    /**
     * 获取账户详情
     */
    public Account getAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账户不存在"));
    }
}

