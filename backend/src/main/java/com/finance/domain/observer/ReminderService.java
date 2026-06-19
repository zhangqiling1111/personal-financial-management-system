package com.finance.domain.observer;

import com.finance.domain.model.LoanRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * 提醒服务观察者
 */
@Component
@Slf4j
public class ReminderService implements LoanObserver {
    @Override
    public void update(LoanRecord loanRecord) {
        // 检查还款日是否临近
        LocalDate today = LocalDate.now();
        LocalDate dueDate = loanRecord.getDueDate();
        
        long daysUntilDue = ChronoUnit.DAYS.between(today, dueDate);
        
        if (daysUntilDue <= 7 && daysUntilDue > 0) {
            log.info("还款提醒：{} 的 {} 元借款将在 {} 天后到期", 
                    loanRecord.getCounterparty(), 
                    loanRecord.getAmount(), 
                    daysUntilDue);
            // TODO: 发送系统通知或短信
        } else if (daysUntilDue < 0 && loanRecord.getStatus() != LoanRecord.LoanStatus.PAID) {
            log.warn("逾期提醒：{} 的 {} 元借款已逾期 {} 天", 
                    loanRecord.getCounterparty(), 
                    loanRecord.getAmount(), 
                    Math.abs(daysUntilDue));
            // TODO: 发送逾期警告
        }
    }
}

