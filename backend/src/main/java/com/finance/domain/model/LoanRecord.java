package com.finance.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 借贷记录领域模型（被观察者）
 */
@Entity
@Table(name = "loan_records")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "user", "account", "relatedTransaction"})
public class LoanRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private LoanType type;

    @Column(nullable = false, length = 50)
    private String counterparty; // 借款人/出借人

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(precision = 5, scale = 2)
    private BigDecimal interestRate; // 利率（百分比）

    @Column(nullable = false)
    private LocalDate loanDate;

    @Column(nullable = false)
    private LocalDate dueDate; // 还款日

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status;

    @Column(precision = 15, scale = 2)
    private BigDecimal repaidAmount; // 已还金额

    @Column(length = 500)
    private String remark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id")
    private Transaction relatedTransaction; // 关联的收支记录

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = LoanStatus.UNPAID;
        }
        if (repaidAmount == null) {
            repaidAmount = BigDecimal.ZERO;
        }
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 借贷类型枚举
     */
    public enum LoanType {
        LEND("借出"),
        BORROW("借入");

        private final String description;

        LoanType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 借贷状态枚举
     */
    public enum LoanStatus {
        UNPAID("未还"),
        PARTIAL("部分还"),
        PAID("已还"),
        OVERDUE("逾期");

        private final String description;

        LoanStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}

