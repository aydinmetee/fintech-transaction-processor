package com.fintech.processor.dto;

import com.fintech.processor.entity.Currency;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * Record for creating a new account.
 */
public record AccountCreateRequest(
        @NotBlank(message = "Owner name is required") String ownerName,

        @NotNull(message = "Currency is required") Currency currency) {
}
