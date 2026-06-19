package com.finance.presentation.controller;

import com.finance.application.service.TransactionService;
import com.finance.domain.model.Transaction;
import com.finance.infrastructure.util.AuthUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 收支控制器
 */
@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;
    private final AuthUtil authUtil;

    @PostMapping
    public ResponseEntity<?> createTransaction(@RequestBody CreateTransactionRequest request) {
        try {
            // 验证用户权限
            if (!authUtil.hasAccessToUser(request.getUserId())) {
                return ResponseEntity.status(403).body("无权限为其他用户创建交易记录");
            }
            Transaction transaction = transactionService.createTransaction(
                    request.getUserId(),
                    Transaction.TransactionType.valueOf(request.getType()),
                    request.getAmount(),
                    request.getTransactionTime(),
                    request.getAccountId(),
                    request.getCategoryId(),
                    request.getRemark()
            );
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserTransactions(@PathVariable Long userId) {
        // 验证用户权限
        if (!authUtil.hasAccessToUser(userId)) {
            return ResponseEntity.status(403).body("无权限查看其他用户的交易记录");
        }
        return ResponseEntity.ok(transactionService.getUserTransactions(userId));
    }

    @GetMapping("/user/{userId}/range")
    public ResponseEntity<?> getTransactionsByRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        // 验证用户权限
        if (!authUtil.hasAccessToUser(userId)) {
            return ResponseEntity.status(403).body("无权限查看其他用户的交易记录");
        }
        return ResponseEntity.ok(transactionService.getTransactionsByTimeRange(userId, start, end));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTransaction(@PathVariable Long id, @RequestBody UpdateTransactionRequest request) {
        try {
            Transaction transaction = transactionService.updateTransaction(
                    id,
                    request.getAmount(),
                    request.getTransactionTime(),
                    request.getAccountId(),
                    request.getCategoryId(),
                    request.getRemark()
            );
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTransaction(@PathVariable Long id) {
        try {
            transactionService.deleteTransaction(id);
            return ResponseEntity.ok().body("删除成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Data
    static class CreateTransactionRequest {
        private Long userId;
        private String type;
        private BigDecimal amount;
        private LocalDateTime transactionTime;
        private Long accountId;
        private Long categoryId;
        private String remark;
    }

    @Data
    static class UpdateTransactionRequest {
        private BigDecimal amount;
        private LocalDateTime transactionTime;
        private Long accountId;
        private Long categoryId;
        private String remark;
    }
}

