package com.fintech.processor.dto;

import com.fintech.processor.entity.Currency;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record TransferRequest(
        @NotNull(message = "Source account ID is required") Long sourceAccountId,

        @NotNull(message = "Target account ID is required") Long targetAccountId,

        @NotNull(message = "Amount is required") @Positive(message = "Amount must be positive") BigDecimal amount,

        @NotNull(message = "Currency is required") Currency currency) {
}
