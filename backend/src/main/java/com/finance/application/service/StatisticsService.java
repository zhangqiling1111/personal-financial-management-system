package com.finance.application.service;

import com.finance.application.dto.StatisticsResult;
import com.finance.domain.strategy.StatisticsStrategy;
import com.finance.domain.strategy.StatisticsStrategyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * 统计分析服务
 */
@Service
@RequiredArgsConstructor
public class StatisticsService {
    private final StatisticsStrategyFactory strategyFactory;

    /**
     * 执行统计
     * @param userId 用户ID
     * @param type 统计类型（category/account/time）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    // 暂时注释掉缓存，避免Redis未启动时出错
    // @Cacheable(value = "statistics", key = "#userId + '_' + #type + '_' + #startDate + '_' + #endDate")
    public StatisticsResult getStatistics(Long userId, String type, LocalDate startDate, LocalDate endDate) {
        try {
            StatisticsStrategy strategy = strategyFactory.getStrategy(type);
            return strategy.execute(userId, startDate, endDate);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("统计执行失败: " + e.getMessage(), e);
        }
    }
}

