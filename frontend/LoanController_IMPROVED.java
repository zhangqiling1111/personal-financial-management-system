package com.finance.presentation.controller;

import com.finance.application.service.LoanService;
import com.finance.domain.model.LoanRecord;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 借贷控制器 - 改进版本
 * 支持从认证信息中自动获取用户ID
 */
@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {
    private final LoanService loanService;

    /**
     * 创建新的借贷记录
     */
    @PostMapping
    public ResponseEntity<?> createLoan(@RequestBody CreateLoanRequest request) {
        try {
            // 如果请求中没有userId，从认证信息中获取
            Long userId = request.getUserId();
            if (userId == null) {
                userId = getCurrentUserId();
            }
            
            LoanRecord loanRecord = loanService.createLoanRecord(
                    LoanRecord.LoanType.valueOf(request.getType()),
                    request.getCounterparty(),
                    request.getAmount(),
                    request.getInterestRate(),
                    request.getLoanDate(),
                    request.getDueDate(),
                    userId,
                    request.getAccountId(),
                    request.getRemark()
            );
            return ResponseEntity.ok(loanRecord);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 获取用户的借贷记录列表
     * 支持两种方式：
     * 1. GET /api/loans/user/{userId} - 指定用户ID
     * 2. GET /api/loans - 获取当前登录用户的借贷记录
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LoanRecord>> getUserLoans(@PathVariable Long userId) {
        List<LoanRecord> loans = loanService.getUserLoans(userId);
        return ResponseEntity.ok(loans);
    }

    /**
     * 获取当前登录用户的借贷记录
     */
    @GetMapping
    public ResponseEntity<List<LoanRecord>> getMyLoans() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.badRequest().build();
        }
        List<LoanRecord> loans = loanService.getUserLoans(userId);
        return ResponseEntity.ok(loans);
    }

    /**
     * 还款
     */
    @PutMapping("/{id}/repay")
    public ResponseEntity<?> updateRepayment(@PathVariable Long id, @RequestBody RepayRequest request) {
        try {
            LoanRecord loanRecord = loanService.updateRepayment(id, request.getRepaidAmount());
            return ResponseEntity.ok(loanRecord);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 获取借贷统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.badRequest().build();
        }
        // TODO: 实现统计逻辑
        return ResponseEntity.ok(new Object());
    }

    /**
     * 从认证信息中获取当前用户ID
     * 
     * 注意：这个方法需要根据你的认证实现进行调整
     * 如果使用JWT，可能需要从token中解析用户ID
     * 如果使用Spring Security，可能需要从UserDetails中获取
     */
    private Long getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                // 方法1：如果principal是UserDetails
                Object principal = authentication.getPrincipal();
                if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                    String username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
                    // 根据username查询用户ID
                    // return userService.getUserIdByUsername(username);
                }
                
                // 方法2：如果使用JWT，可以从token中获取
                // String token = extractTokenFromRequest();
                // return jwtTokenProvider.getUserIdFromToken(token);
                
                // 方法3：直接从authentication的name属性
                String name = authentication.getName();
                // 这里需要根据你的实现调整
                // 例如：return Long.parseLong(name);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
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
