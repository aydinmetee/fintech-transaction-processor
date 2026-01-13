package com.fintech.processor.service;

import com.fintech.processor.dto.AccountCreateRequest;
import com.fintech.processor.dto.AccountResponse;

public interface AccountService {
    AccountResponse createAccount(AccountCreateRequest request);

    AccountResponse getAccount(Long id);
}
