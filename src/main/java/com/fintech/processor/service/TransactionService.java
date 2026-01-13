package com.fintech.processor.service;

import com.fintech.processor.dto.TransferRequest;
import com.fintech.processor.dto.TransferResponse;

public interface TransactionService {
    TransferResponse transfer(TransferRequest request);
}
