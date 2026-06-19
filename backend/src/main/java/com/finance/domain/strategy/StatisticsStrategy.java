package com.finance.domain.strategy;

import com.finance.application.dto.StatisticsResult;

import java.time.LocalDate;

/**
 * 统计分析策略接口（策略模式）
 */
public interface StatisticsStrategy {
    /**
     * 执行统计
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    StatisticsResult execute(Long userId, LocalDate startDate, LocalDate endDate);
}

