package com.fintech.processor.service.impl;

import com.fintech.processor.dto.TransferRequest;
import com.fintech.processor.dto.TransferResponse;
import com.fintech.processor.entity.Account;
import com.fintech.processor.entity.Currency;
import com.fintech.processor.entity.Transaction;
import com.fintech.processor.entity.TransactionStatus;
import com.fintech.processor.exception.InsufficientBalanceException;
import com.fintech.processor.exception.ResourceNotFoundException;
import com.fintech.processor.repository.AccountRepository;
import com.fintech.processor.repository.TransactionRepository;
import com.fintech.processor.service.ExchangeRateService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private ExchangeRateService exchangeRateService;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    @Test
    @DisplayName("Happy Path: Internal Transfer with Same Currency")
    void given_SameCurrencyAndSufficientBalance_when_Transfer_then_Success() {
        // Given
        Long sourceId = 1L;
        Long targetId = 2L;
        BigDecimal amount = new BigDecimal("100.00");
        Currency currency = Currency.USD;

        Account source = Account.builder()
                .id(sourceId)
                .currency(Currency.USD)
                .balance(new BigDecimal("500.00"))
                .build();

        Account target = Account.builder()
                .id(targetId)
                .currency(Currency.USD)
                .balance(new BigDecimal("200.00"))
                .build();

        TransferRequest request = new TransferRequest(sourceId, targetId, amount, currency);

        when(accountRepository.findById(sourceId)).thenReturn(Optional.of(source));
        when(accountRepository.findById(targetId)).thenReturn(Optional.of(target));

        when(exchangeRateService.convert(amount, Currency.USD, Currency.USD)).thenReturn(amount);

        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction t = invocation.getArgument(0);
            t.setId(100L);
            return t;
        });

        // When
        TransferResponse response = transactionService.transfer(request);

        // Then
        assertThat(response.status()).isEqualTo(TransactionStatus.SUCCESS);
        assertThat(response.message()).isEqualTo("Transfer successful");

        // Verify balances updated
        assertThat(source.getBalance()).isEqualByComparingTo("400.00");
        assertThat(target.getBalance()).isEqualByComparingTo("300.00");

        // Verify Repository interactions
        verify(accountRepository).save(source);
        verify(accountRepository).save(target);
        verify(transactionRepository).save(any(Transaction.class));
        verify(exchangeRateService).convert(amount, currency, target.getCurrency());

    }

    @Test
    @DisplayName("Happy Path: Cross-Currency Transfer")
    void given_DifferentCurrencyAndSufficientBalance_when_Transfer_then_Success() {
        // Given
        Long sourceId = 1L;
        Long targetId = 2L;
        BigDecimal amount = new BigDecimal("100.00");
        Currency requestCurrency = Currency.USD;

        Account source = Account.builder()
                .id(sourceId)
                .currency(Currency.USD)
                .balance(new BigDecimal("500.00"))
                .build();

        Account target = Account.builder()
                .id(targetId)
                .currency(Currency.TRY)
                .balance(new BigDecimal("1000.00"))
                .build();

        TransferRequest request = new TransferRequest(sourceId, targetId, amount, requestCurrency);

        when(accountRepository.findById(sourceId)).thenReturn(Optional.of(source));
        when(accountRepository.findById(targetId)).thenReturn(Optional.of(target));

        BigDecimal expectedTargetAmount = new BigDecimal("3000.00");
        when(exchangeRateService.convert(amount, Currency.USD, Currency.TRY))
                .thenReturn(expectedTargetAmount);

        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction t = invocation.getArgument(0);
            t.setId(101L);
            return t;
        });

        // When
        TransferResponse response = transactionService.transfer(request);

        // Then
        assertThat(response.status()).isEqualTo(TransactionStatus.SUCCESS);

        // Source Balance: 500 - 100 = 400 USD
        assertThat(source.getBalance()).isEqualByComparingTo("400.00");

        // Target Balance: 1000 + 3000 = 4000 TRY
        assertThat(target.getBalance()).isEqualByComparingTo("4000.00");

        verify(exchangeRateService, times(1)).convert(amount, Currency.USD, Currency.TRY);
        verify(accountRepository).save(source);
        verify(accountRepository).save(target);
    }

    @Test
    @DisplayName("Exception Case: Insufficient Funds")
    void given_InsufficientBalance_when_Transfer_then_ThrowException() {
        // Given
        Long sourceId = 1L;
        Long targetId = 2L;
        BigDecimal transferAmount = new BigDecimal("1000.00");

        Account source = Account.builder()
                .id(sourceId)
                .currency(Currency.USD)
                .balance(new BigDecimal("500.00")) // Not enough for 1000
                .build();

        Account target = Account.builder().id(targetId).build();

        TransferRequest request = new TransferRequest(sourceId, targetId, transferAmount, Currency.USD);

        when(accountRepository.findById(sourceId)).thenReturn(Optional.of(source));
        when(accountRepository.findById(targetId)).thenReturn(Optional.of(target));

        // When
        Throwable thrown = catchThrowable(() -> transactionService.transfer(request));

        // Then
        assertThat(thrown)
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("Insufficient funds in source account");

        // Verify NO saves occurred
        verify(accountRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Exception Case: Account Not Found (Source)")
    void given_SourceAccountNotFound_when_Transfer_then_ThrowException() {
        // Given
        Long sourceId = 99L;
        TransferRequest request = new TransferRequest(sourceId, 2L, BigDecimal.TEN, Currency.USD);

        when(accountRepository.findById(sourceId)).thenReturn(Optional.empty());

        // When
        Throwable thrown = catchThrowable(() -> transactionService.transfer(request));

        // Then
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Source account not found");

        verify(transactionRepository, never()).save(any());
    }
}
