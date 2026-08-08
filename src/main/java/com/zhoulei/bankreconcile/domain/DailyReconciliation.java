package com.zhoulei.bankreconcile.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Getter @Setter @NoArgsConstructor
@Table(name = "daily_reconciliation", uniqueConstraints = @UniqueConstraint(columnNames = "reconciliationDate"))
public class DailyReconciliation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private LocalDate reconciliationDate;
    @Column(nullable = false) private long transactionCount;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal totalAmount;
    @Column(nullable = false, length = 16) private String result;
    public DailyReconciliation(LocalDate date, long count, BigDecimal amount, String result) { this.reconciliationDate = date; this.transactionCount = count; this.totalAmount = amount; this.result = result; }
}
