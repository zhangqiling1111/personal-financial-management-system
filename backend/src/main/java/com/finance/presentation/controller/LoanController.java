package com.finance.presentation.controller;

import com.finance.application.service.LoanService;
import com.finance.domain.model.LoanRecord;
import com.finance.infrastructure.util.AuthUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 借贷控制器
 */
@RestController
@RequestMapping("/loans")
@RequiredArgsConstructor
public class LoanController {
    private final LoanService loanService;
    private final AuthUtil authUtil;

    @PostMapping
    public ResponseEntity<?> createLoan(@RequestBody CreateLoanRequest request) {
        try {
            // 验证用户权限
            if (!authUtil.hasAccessToUser(request.getUserId())) {
                return ResponseEntity.status(403).body("无权限为其他用户创建借贷记录");
            }
            LoanRecord loanRecord = loanService.createLoanRecord(
                    LoanRecord.LoanType.valueOf(request.getType()),
                    request.getCounterparty(),
                    request.getAmount(),
                    request.getInterestRate(),
                    request.getLoanDate(),
                    request.getDueDate(),
                    request.getUserId(),
                    request.getAccountId(),
                    request.getRemark()
            );
            return ResponseEntity.ok(loanRecord);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserLoans(@PathVariable Long userId) {
        // 验证用户权限
        if (!authUtil.hasAccessToUser(userId)) {
            return ResponseEntity.status(403).body("无权限查看其他用户的借贷记录");
        }
        return ResponseEntity.ok(loanService.getUserLoans(userId));
    }

    @PutMapping("/{id}/repay")
    public ResponseEntity<?> updateRepayment(@PathVariable Long id, @RequestBody RepayRequest request) {
        try {
            LoanRecord loanRecord = loanService.updateRepayment(id, request.getRepaidAmount());
            return ResponseEntity.ok(loanRecord);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Data
    static class CreateLoanRequest {
        private String type;
        private String counterparty;
        private BigDecimal amount;
        private BigDecimal interestRate;
        private LocalDate loanDate;
        private LocalDate dueDate;
        private Long userId;
        private Long accountId;
        private String remark;
    }

    @Data
    static class RepayRequest {
        private BigDecimal repaidAmount;
    }
}

