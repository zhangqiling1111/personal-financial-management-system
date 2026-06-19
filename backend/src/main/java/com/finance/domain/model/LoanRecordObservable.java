package com.finance.domain.model;

import com.finance.domain.observer.LoanObserver;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 可观察的借贷记录（观察者模式）
 */
@Getter
@Setter
public class LoanRecordObservable {
    private LoanRecord loanRecord;
    private List<LoanObserver> observers = new ArrayList<>();

    public LoanRecordObservable(LoanRecord loanRecord) {
        this.loanRecord = loanRecord;
    }

    /**
     * 添加观察者
     */
    public void addObserver(LoanObserver observer) {
        observers.add(observer);
    }

    /**
     * 移除观察者
     */
    public void removeObserver(LoanObserver observer) {
        observers.remove(observer);
    }

    /**
     * 通知所有观察者
     */
    public void notifyObservers() {
        for (LoanObserver observer : observers) {
            observer.update(loanRecord);
        }
    }

    /**
     * 更新状态并通知观察者
     */
    public void updateStatus(LoanRecord.LoanStatus newStatus) {
        this.loanRecord.setStatus(newStatus);
        notifyObservers();
    }
}

