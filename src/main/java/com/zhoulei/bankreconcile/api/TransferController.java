package com.zhoulei.bankreconcile.api;

import com.zhoulei.bankreconcile.api.dto.TransferRequest;
import com.zhoulei.bankreconcile.domain.*;
import com.zhoulei.bankreconcile.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class TransferController {
    private final TransferService transferService;
    private final ReconciliationService reconciliationService;
    @PostMapping("/transfers")
    public TransferTransaction transfer(@RequestHeader("Idempotency-Key") String key, @Valid @RequestBody TransferRequest request) { return transferService.transfer(key, request); }
    @PostMapping("/reconciliations/{date}") public DailyReconciliation reconcile(@PathVariable LocalDate date) { return reconciliationService.reconcile(date); }
}
