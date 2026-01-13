package com.fintech.processor.service.impl;

import com.fintech.processor.dto.AccountCreateRequest;
import com.fintech.processor.dto.AccountResponse;
import com.fintech.processor.entity.Account;
import com.fintech.processor.exception.ResourceNotFoundException;
import com.fintech.processor.repository.AccountRepository;
import com.fintech.processor.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public AccountResponse createAccount(AccountCreateRequest request) {
        Account account = Account.builder()
                .ownerName(request.ownerName())
                .currency(request.currency())
                .balance(BigDecimal.ZERO) // Initial balance is 0
                .accountNumber(UUID.randomUUID().toString()) // Simple random account number
                .build();

        Account saved = accountRepository.save(account);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        return mapToResponse(account);
    }

    private AccountResponse mapToResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getOwnerName(),
                account.getCurrency(),
                account.getBalance());
    }
}
