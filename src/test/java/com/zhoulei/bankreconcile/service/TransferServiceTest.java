package com.zhoulei.bankreconcile.service;

import com.zhoulei.bankreconcile.api.dto.TransferRequest;
import com.zhoulei.bankreconcile.domain.Account;
import com.zhoulei.bankreconcile.domain.TransferTransaction;
import com.zhoulei.bankreconcile.repository.AccountRepository;
import com.zhoulei.bankreconcile.repository.TransferTransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {
    @Mock private AccountRepository accountRepository;
    @Mock private TransferTransactionRepository transactionRepository;
    @Mock private StringRedisTemplate redisTemplate;
    @InjectMocks private TransferService transferService;

    @Test
    void shouldDebitCreditAndPersistTransaction() {
        Account from = new Account("A100001", "张三", new BigDecimal("100.00"));
        Account to = new Account("A100002", "李四", new BigDecimal("20.00"));
        when(accountRepository.findForUpdate("A100001")).thenReturn(Optional.of(from));
        when(accountRepository.findForUpdate("A100002")).thenReturn(Optional.of(to));
        when(transactionRepository.save(any(TransferTransaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransferTransaction result = transferService.transfer("demo-key-001", new TransferRequest("A100001", "A100002", new BigDecimal("30.00")));

        assertThat(from.getBalance()).isEqualByComparingTo("70.00");
        assertThat(to.getBalance()).isEqualByComparingTo("50.00");
        assertThat(result.getStatus()).isEqualTo("SUCCESS");
        verify(transactionRepository).save(any(TransferTransaction.class));
    }

    @Test
    void shouldRejectWhenBalanceIsInsufficient() {
        Account from = new Account("A100001", "张三", new BigDecimal("20.00"));
        Account to = new Account("A100002", "李四", BigDecimal.ZERO);
        when(accountRepository.findForUpdate("A100001")).thenReturn(Optional.of(from));
        when(accountRepository.findForUpdate("A100002")).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> transferService.transfer("demo-key-002",
                new TransferRequest("A100001", "A100002", new BigDecimal("30.00"))))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(from.getBalance()).isEqualByComparingTo("20.00");
        assertThat(to.getBalance()).isEqualByComparingTo("0.00");
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectWhenTransferringToTheSameAccount() {
        assertThatThrownBy(() -> transferService.transfer("demo-key-003",
                new TransferRequest("A100001", "A100001", new BigDecimal("1.00"))))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(accountRepository, transactionRepository);
    }
}
