package com.zhoulei.bankreconcile.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record TransferRequest(@NotBlank String fromAccountNo, @NotBlank String toAccountNo, @NotNull @DecimalMin(value = "0.01") BigDecimal amount) {}
