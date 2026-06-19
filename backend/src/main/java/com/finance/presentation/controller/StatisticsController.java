package com.finance.presentation.controller;

import com.finance.application.dto.StatisticsResult;
import com.finance.application.service.StatisticsService;
import com.finance.infrastructure.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 统计分析控制器
 */
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    private final StatisticsService statisticsService;
    private final AuthUtil authUtil;

    @GetMapping("/{userId}")
    public ResponseEntity<?> getStatistics(
            @PathVariable Long userId,
            @RequestParam String type,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            // 验证用户权限
            if (!authUtil.hasAccessToUser(userId)) {
                return ResponseEntity.status(403).body("无权限查看其他用户的统计数据");
            }
            // 解析日期字符串（格式：YYYY-MM-DD）
            LocalDate start;
            LocalDate end;
            try {
                start = LocalDate.parse(startDate);
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("开始日期格式错误: " + startDate + ", 期望格式: YYYY-MM-DD");
            }
            try {
                end = LocalDate.parse(endDate);
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("结束日期格式错误: " + endDate + ", 期望格式: YYYY-MM-DD");
            }
            
            // 验证日期范围
            if (start.isAfter(end)) {
                return ResponseEntity.badRequest().body("开始日期不能晚于结束日期");
            }
            
            StatisticsResult result = statisticsService.getStatistics(userId, type, start, end);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace(); // 打印错误堆栈以便调试
            return ResponseEntity.badRequest().body("统计查询失败: " + e.getMessage());
        }
    }
}

