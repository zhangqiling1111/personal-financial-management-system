package com.finance.domain.strategy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 统计策略工厂
 */
@Component
public class StatisticsStrategyFactory {
    private final Map<String, StatisticsStrategy> strategies;

    @Autowired
    public StatisticsStrategyFactory(Map<String, StatisticsStrategy> strategies) {
        this.strategies = strategies;
    }

    /**
     * 根据类型获取策略
     * @param type 策略类型（category/account/time）
     * @return 统计策略
     */
    public StatisticsStrategy getStrategy(String type) {
        String strategyName = type.toLowerCase() + "Statistics";
        StatisticsStrategy strategy = strategies.get(strategyName);
        if (strategy == null) {
            throw new IllegalArgumentException("不支持的统计类型: " + type);
        }
        return strategy;
    }
}

