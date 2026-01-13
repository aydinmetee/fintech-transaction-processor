package com.fintech.processor.dto;

import com.fintech.processor.entity.Currency;
import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String accountNumber,
        String ownerName,
        Currency currency,
        BigDecimal balance) {
}
