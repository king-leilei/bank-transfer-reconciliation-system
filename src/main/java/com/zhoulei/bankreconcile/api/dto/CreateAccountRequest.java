package com.zhoulei.bankreconcile.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record CreateAccountRequest(@NotBlank @Pattern(regexp = "[A-Za-z0-9]{6,32}") String accountNo, @NotBlank String ownerName, @NotNull @DecimalMin("0.00") BigDecimal initialBalance) {}
