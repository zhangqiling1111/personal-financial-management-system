package com.finance.domain.repository;

import com.finance.domain.model.LoanRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoanRecordRepository extends JpaRepository<LoanRecord, Long> {
    List<LoanRecord> findByUserId(Long userId);
    List<LoanRecord> findByUserIdAndType(Long userId, LoanRecord.LoanType type);
    List<LoanRecord> findByUserIdAndStatus(Long userId, LoanRecord.LoanStatus status);
    List<LoanRecord> findByUserIdAndDueDateBetween(Long userId, LocalDate start, LocalDate end);
}

