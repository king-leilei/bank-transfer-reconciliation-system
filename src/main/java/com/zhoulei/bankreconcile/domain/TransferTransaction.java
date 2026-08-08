package com.zhoulei.bankreconcile.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Getter @Setter @NoArgsConstructor
@Table(name = "transfer_transactions", indexes = @Index(name = "idx_tx_created_at", columnList = "createdAt"))
public class TransferTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 40) private String transactionNo;
    @Column(nullable = false, length = 32) private String fromAccountNo;
    @Column(nullable = false, length = 32) private String toAccountNo;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 16) private String status;
    @Column(nullable = false) private LocalDateTime createdAt;
    public TransferTransaction(String transactionNo, String from, String to, BigDecimal amount) { this.transactionNo = transactionNo; this.fromAccountNo = from; this.toAccountNo = to; this.amount = amount; this.status = "SUCCESS"; this.createdAt = LocalDateTime.now(); }
}
