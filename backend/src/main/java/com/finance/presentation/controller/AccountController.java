package com.finance.presentation.controller;

import com.finance.application.service.AccountService;
import com.finance.domain.model.Account;
import com.finance.infrastructure.util.AuthUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 账户控制器
 */
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    private final AuthUtil authUtil;

    @PostMapping
    public ResponseEntity<?> createAccount(@RequestBody CreateAccountRequest request) {
        try {
            // 验证用户权限
            if (!authUtil.hasAccessToUser(request.getUserId())) {
                return ResponseEntity.status(403).body("无权限创建其他用户的账户");
            }
            Account account = accountService.createAccount(
                    request.getUserId(),
                    Account.AccountType.valueOf(request.getType()),
                    request.getName(),
                    request.getBankName(),
                    request.getCardNumber()
            );
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserAccounts(@PathVariable Long userId) {
        // 验证用户权限
        if (!authUtil.hasAccessToUser(userId)) {
            return ResponseEntity.status(403).body("无权限查看其他用户的账户");
        }
        return ResponseEntity.ok(accountService.getUserAccounts(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccount(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAccount(@PathVariable Long id, @RequestBody UpdateAccountRequest request) {
        try {
            Account account = accountService.updateAccount(id, request.getName(), 
                    request.getBankName(), request.getRemark());
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/balance")
    public ResponseEntity<?> updateBalance(@PathVariable Long id, @RequestBody UpdateBalanceRequest request) {
        try {
            Account account = accountService.updateBalance(id, request.getBalance());
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/freeze")
    public ResponseEntity<?> freezeAccount(@PathVariable Long id) {
        try {
            Account account = accountService.freezeAccount(id);
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/unfreeze")
    public ResponseEntity<?> unfreezeAccount(@PathVariable Long id) {
        try {
            Account account = accountService.unfreezeAccount(id);
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<?> closeAccount(@PathVariable Long id) {
        try {
            Account account = accountService.closeAccount(id);
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Data
    static class CreateAccountRequest {
        private Long userId;
        private String type;
        private String name;
        private String bankName;
        private String cardNumber;
    }

    @Data
    static class UpdateAccountRequest {
        private String name;
        private String bankName;
        private String remark;
    }

    @Data
    static class UpdateBalanceRequest {
        private BigDecimal balance;
    }
}

