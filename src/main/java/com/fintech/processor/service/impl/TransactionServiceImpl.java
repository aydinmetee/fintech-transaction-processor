package com.fintech.processor.service.impl;

import com.fintech.processor.dto.TransferRequest;
import com.fintech.processor.dto.TransferResponse;
import com.fintech.processor.entity.Account;
import com.fintech.processor.entity.Transaction;
import com.fintech.processor.entity.TransactionStatus;
import com.fintech.processor.exception.InsufficientBalanceException;
import com.fintech.processor.exception.ResourceNotFoundException;
import com.fintech.processor.repository.AccountRepository;
import com.fintech.processor.repository.TransactionRepository;
import com.fintech.processor.service.ExchangeRateService;
import com.fintech.processor.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final ExchangeRateService exchangeRateService;

    private static final BigDecimal FRAUD_LIMIT = new BigDecimal("100000");

    @Override
    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        log.info("Initiating transfer from {} to {} amount {}", request.sourceAccountId(), request.targetAccountId(),
                request.amount());

        Account source = accountRepository.findById(request.sourceAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found"));
        Account target = accountRepository.findById(request.targetAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Target account not found"));

        BigDecimal amountToDeduct;
        if (request.currency() == source.getCurrency()) {
            amountToDeduct = request.amount();
        } else {
            amountToDeduct = exchangeRateService.convert(request.amount(), request.currency(), source.getCurrency());
        }

        if (source.getBalance().compareTo(amountToDeduct) < 0) {
            throw new InsufficientBalanceException("Insufficient funds in source account");
        }

        boolean isFraudCheck = request.amount().compareTo(FRAUD_LIMIT) > 0;

        BigDecimal amountToAdd = exchangeRateService.convert(request.amount(), request.currency(),
                target.getCurrency());

        source.setBalance(source.getBalance().subtract(amountToDeduct));

        if (!isFraudCheck) {
            target.setBalance(target.getBalance().add(amountToAdd));
        } else {
            log.warn("Transaction flagged for FRAUD CHECK. Source deducted but Target NOT credited yet.");
        }

        accountRepository.save(source);
        accountRepository.save(target);

        Transaction transaction = Transaction.builder()
                .sourceAccountId(source.getId())
                .targetAccountId(target.getId())
                .amount(request.amount())
                .currency(request.currency())
                .status(isFraudCheck ? TransactionStatus.FRAUD_CHECK : TransactionStatus.SUCCESS)
                .description(isFraudCheck ? "Amount exceeded limit, pending approval" : "Transfer successful")
                .build();

        Transaction savedTx = transactionRepository.save(transaction);

        return new TransferResponse(
                savedTx.getId(),
                savedTx.getStatus(),
                savedTx.getDescription());
    }
}
