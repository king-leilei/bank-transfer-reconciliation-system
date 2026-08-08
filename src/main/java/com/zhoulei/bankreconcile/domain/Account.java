package com.zhoulei.bankreconcile.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity @Getter @Setter @NoArgsConstructor
@Table(name = "accounts", uniqueConstraints = @UniqueConstraint(columnNames = "accountNo"))
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 32) private String accountNo;
    @Column(nullable = false, length = 64) private String ownerName;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal balance = BigDecimal.ZERO;
    @Version private Long version;
    public Account(String accountNo, String ownerName, BigDecimal balance) { this.accountNo = accountNo; this.ownerName = ownerName; this.balance = balance; }
}
