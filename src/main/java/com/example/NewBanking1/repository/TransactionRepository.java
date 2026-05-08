package com.example.NewBanking1.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.NewBanking1.entity.TransactionEntity;

public interface TransactionRepository
        extends JpaRepository<TransactionEntity, Long> {

    // For mini statement (latest transactions)
    List<TransactionEntity>
    findTop10ByAccountIdOrderByTxnTimeDesc(Long accountId);

    // If you want ALL transactions
    List<TransactionEntity>
    findByAccountIdOrderByTxnTimeDesc(Long accountId);

	
}