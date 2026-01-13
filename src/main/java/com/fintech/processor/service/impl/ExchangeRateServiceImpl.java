package com.fintech.processor.service.impl;

import com.fintech.processor.entity.Currency;
import com.fintech.processor.service.ExchangeRateService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ExchangeRateServiceImpl implements ExchangeRateService {

    /**
     * Converts an amount from source currency to target currency.
     * 
     * Mock Rates:
     * USD -> TRY: 30.0
     * EUR -> TRY: 32.0
     * USD -> EUR: 0.93
     * 
     */
    @Override
    public BigDecimal convert(BigDecimal amount, Currency from, Currency to) {
        if (from == to) {
            return amount;
        }

        BigDecimal rate = getRate(from, to);
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_EVEN);
    }

    private BigDecimal getRate(Currency from, Currency to) {
        // Mock implementation logic
        if (from == Currency.USD && to == Currency.TRY)
            return BigDecimal.valueOf(30.0);
        if (from == Currency.TRY && to == Currency.USD)
            return BigDecimal.valueOf(1.0 / 30.0);

        if (from == Currency.EUR && to == Currency.TRY)
            return BigDecimal.valueOf(32.0);
        if (from == Currency.TRY && to == Currency.EUR)
            return BigDecimal.valueOf(1.0 / 32.0);

        if (from == Currency.USD && to == Currency.EUR)
            return BigDecimal.valueOf(0.93);
        if (from == Currency.EUR && to == Currency.USD)
            return BigDecimal.valueOf(1.0 / 0.93);

        return BigDecimal.ONE;
    }
}
