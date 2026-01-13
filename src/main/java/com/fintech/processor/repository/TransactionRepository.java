package com.fintech.processor.repository;

import com.fintech.processor.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findBySourceAccountId(Long sourceAccountId);

    List<Transaction> findByTargetAccountId(Long targetAccountId);
}
