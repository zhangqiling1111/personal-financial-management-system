package com.finance.domain.observer;

import com.finance.domain.model.LoanRecord;

/**
 * 借贷观察者接口（观察者模式）
 */
public interface LoanObserver {
    /**
     * 当借贷记录状态更新时调用
     * @param loanRecord 借贷记录
     */
    void update(LoanRecord loanRecord);
}

