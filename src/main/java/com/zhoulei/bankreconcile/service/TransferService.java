package com.zhoulei.bankreconcile.service;

import com.zhoulei.bankreconcile.api.dto.TransferRequest;
import com.zhoulei.bankreconcile.domain.*;
import com.zhoulei.bankreconcile.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class TransferService {
    private final AccountRepository accountRepository;
    private final TransferTransactionRepository transactionRepository;
    private final StringRedisTemplate redisTemplate;
    @Transactional
    public TransferTransaction transfer(String idempotencyKey, TransferRequest request) {
        if (request.fromAccountNo().equals(request.toAccountNo())) throw new IllegalArgumentException("转出和转入账户不能相同");
        String key = "transfer:idempotency:" + idempotencyKey;
        try {
            if (!Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, "PROCESSING", Duration.ofHours(24)))) throw new IllegalArgumentException("请勿重复提交");
        } catch (Exception ignored) { /* Redis 不可用时仍由数据库事务保证余额一致性 */ }
        // 固定加锁顺序，避免 A→B 与 B→A 并发转账时产生死锁。
        boolean fromFirst = request.fromAccountNo().compareTo(request.toAccountNo()) < 0;
        String firstNo = fromFirst ? request.fromAccountNo() : request.toAccountNo();
        String secondNo = fromFirst ? request.toAccountNo() : request.fromAccountNo();
        Account first = accountRepository.findForUpdate(firstNo).orElseThrow(() -> new IllegalArgumentException("账户不存在：" + firstNo));
        Account second = accountRepository.findForUpdate(secondNo).orElseThrow(() -> new IllegalArgumentException("账户不存在：" + secondNo));
        Account from = fromFirst ? first : second;
        Account to = fromFirst ? second : first;
        if (from.getBalance().compareTo(request.amount()) < 0) throw new IllegalArgumentException("余额不足");
        from.setBalance(from.getBalance().subtract(request.amount()));
        to.setBalance(to.getBalance().add(request.amount()));
        TransferTransaction tx = transactionRepository.save(new TransferTransaction("TX" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(), from.getAccountNo(), to.getAccountNo(), request.amount()));
        try { redisTemplate.opsForValue().set(key, tx.getTransactionNo(), Duration.ofHours(24)); } catch (Exception ignored) {}
        return tx;
    }
}
