package com.zhoulei.bankreconcile.repository;

import com.zhoulei.bankreconcile.domain.TransferTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface TransferTransactionRepository extends JpaRepository<TransferTransaction, Long> {
    List<TransferTransaction> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
