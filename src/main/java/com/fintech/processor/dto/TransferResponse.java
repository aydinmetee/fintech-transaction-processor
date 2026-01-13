package com.fintech.processor.dto;

import com.fintech.processor.entity.TransactionStatus;

public record TransferResponse(
        Long transactionId,
        TransactionStatus status,
        String message) {
}
