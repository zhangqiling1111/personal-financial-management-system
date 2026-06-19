package com.finance.domain.observer;

import com.finance.domain.model.LoanRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 报表服务观察者
 */
@Component
@Slf4j
public class ReportService implements LoanObserver {
    @Override
    public void update(LoanRecord loanRecord) {
        log.info("报表更新：借贷记录 {} 状态变更为 {}", 
                loanRecord.getId(), 
                loanRecord.getStatus());
        // TODO: 更新统计报表缓存
    }
}

