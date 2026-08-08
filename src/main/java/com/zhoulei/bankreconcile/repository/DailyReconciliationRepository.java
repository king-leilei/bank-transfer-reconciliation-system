package com.zhoulei.bankreconcile.repository;

import com.zhoulei.bankreconcile.domain.DailyReconciliation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface DailyReconciliationRepository extends JpaRepository<DailyReconciliation, Long> { Optional<DailyReconciliation> findByReconciliationDate(LocalDate date); }
