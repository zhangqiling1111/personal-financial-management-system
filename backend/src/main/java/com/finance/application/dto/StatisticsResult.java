package com.finance.application.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 统计结果DTO
 */
@Data
public class StatisticsResult {
    private String type;
    private Map<String, BigDecimal> data;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;
}

