package com.fintech.processor.service;

import com.fintech.processor.entity.Currency;
import java.math.BigDecimal;

public interface ExchangeRateService {
    BigDecimal convert(BigDecimal amount, Currency from, Currency to);
}
