package com.zhoulei.bankreconcile.service;

import com.zhoulei.bankreconcile.domain.*;
import com.zhoulei.bankreconcile.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

@Service @RequiredArgsConstructor
public class ReconciliationService {
    private final TransferTransactionRepository transactionRepository;
    private final DailyReconciliationRepository reconciliationRepository;
    @Transactional
    public DailyReconciliation reconcile(LocalDate date) {
        List<TransferTransaction> txs = transactionRepository.findByCreatedAtBetween(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        BigDecimal total = txs.stream().map(TransferTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        DailyReconciliation r = reconciliationRepository.findByReconciliationDate(date).orElse(new DailyReconciliation(date, 0, BigDecimal.ZERO, "BALANCED"));
        r.setTransactionCount(txs.size()); r.setTotalAmount(total); r.setResult("BALANCED");
        return reconciliationRepository.save(r);
    }
}
