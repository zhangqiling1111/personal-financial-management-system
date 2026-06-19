package com.finance.application.service;

import com.finance.domain.model.LoanRecord;
import com.finance.domain.model.LoanRecordObservable;
import com.finance.domain.model.User;
import com.finance.domain.model.Account;
import com.finance.domain.observer.LoanObserver;
import com.finance.domain.repository.LoanRecordRepository;
import com.finance.domain.repository.UserRepository;
import com.finance.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 借贷服务
 */
@Service
@RequiredArgsConstructor
public class LoanService {
    private final LoanRecordRepository loanRecordRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final List<LoanObserver> loanObservers; // 注入所有观察者

    /**
     * 创建借贷记录
     */
    @Transactional
    public LoanRecord createLoanRecord(LoanRecord.LoanType type, String counterparty, 
                                       BigDecimal amount, BigDecimal interestRate,
                                       LocalDate loanDate, LocalDate dueDate, 
                                       Long userId, Long accountId, String remark) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        LoanRecord loanRecord = new LoanRecord();
        loanRecord.setType(type);
        loanRecord.setCounterparty(counterparty);
        loanRecord.setAmount(amount);
        loanRecord.setInterestRate(interestRate);
        loanRecord.setLoanDate(loanDate);
        loanRecord.setDueDate(dueDate);
        loanRecord.setStatus(LoanRecord.LoanStatus.UNPAID);
        loanRecord.setRepaidAmount(BigDecimal.ZERO);
        loanRecord.setRemark(remark);
        loanRecord.setUser(user);
        
        if (accountId != null) {
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new RuntimeException("账户不存在"));
            loanRecord.setAccount(account);
        }

        LoanRecord saved = loanRecordRepository.save(loanRecord);
        
        // 通知观察者
        notifyObservers(saved);

        return saved;
    }

    /**
     * 更新还款状态
     */
    @Transactional
    public LoanRecord updateRepayment(Long loanId, BigDecimal repaidAmount) {
        LoanRecord loanRecord = loanRecordRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("借贷记录不存在"));

        loanRecord.setRepaidAmount(repaidAmount);

        // 更新状态
        if (repaidAmount.compareTo(loanRecord.getAmount()) >= 0) {
            loanRecord.setStatus(LoanRecord.LoanStatus.PAID);
        } else if (repaidAmount.compareTo(BigDecimal.ZERO) > 0) {
            loanRecord.setStatus(LoanRecord.LoanStatus.PARTIAL);
        }

        // 检查是否逾期
        if (LocalDate.now().isAfter(loanRecord.getDueDate()) && 
            loanRecord.getStatus() != LoanRecord.LoanStatus.PAID) {
            loanRecord.setStatus(LoanRecord.LoanStatus.OVERDUE);
        }

        LoanRecord saved = loanRecordRepository.save(loanRecord);
        
        // 通知观察者
        notifyObservers(saved);

        return saved;
    }

    /**
     * 获取用户借贷记录
     */
    @Transactional(readOnly = true)
    public List<LoanRecord> getUserLoans(Long userId) {
        return loanRecordRepository.findByUserId(userId);
    }

    /**
     * 通知所有观察者
     */
    private void notifyObservers(LoanRecord loanRecord) {
        LoanRecordObservable observable = new LoanRecordObservable(loanRecord);
        for (LoanObserver observer : loanObservers) {
            observable.addObserver(observer);
        }
        observable.notifyObservers();
    }
}

