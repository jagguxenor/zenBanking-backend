package com.example.NewBanking1.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.NewBanking1.entity.TransactionEntity;
import com.example.NewBanking1.repository.TransactionRepository;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository txnRepo;

    public void recordCredit(Long accountId,
                             Double amount,
                             Double balanceAfter,
                             String remarks) {

        TransactionEntity txn = new TransactionEntity();
        txn.setAccountId(accountId);
        txn.setType("CREDIT");
        txn.setAmount(amount);
        txn.setBalanceAfter(balanceAfter);
        txn.setRemarks(remarks);
        txn.setTxnTime(LocalDateTime.now());

        txnRepo.save(txn);
    }

    public void recordDebit(Long accountId,
                            Double amount,
                            Double balanceAfter,
                            String remarks) {

        TransactionEntity txn = new TransactionEntity();
        txn.setAccountId(accountId);
        txn.setType("DEBIT");
        txn.setAmount(amount);
        txn.setBalanceAfter(balanceAfter);
        txn.setRemarks(remarks);
        txn.setTxnTime(LocalDateTime.now());

        txnRepo.save(txn);
    }

    public void recordTransfer(Long senderId,
                               Long receiverId,
                               Double amount,
                               Double senderBalance,
                               Double receiverBalance) {

        TransactionEntity debitTxn = new TransactionEntity();
        debitTxn.setAccountId(senderId);
        debitTxn.setType("DEBIT");
        debitTxn.setAmount(amount);
        debitTxn.setBalanceAfter(senderBalance);
        debitTxn.setRemarks("Transfer to " + receiverId);
        debitTxn.setTxnTime(LocalDateTime.now());

        TransactionEntity creditTxn = new TransactionEntity();
        creditTxn.setAccountId(receiverId);
        creditTxn.setType("CREDIT");
        creditTxn.setAmount(amount);
        creditTxn.setBalanceAfter(receiverBalance);
        creditTxn.setRemarks("Transfer from " + senderId);
        creditTxn.setTxnTime(LocalDateTime.now());

        txnRepo.save(debitTxn);
        txnRepo.save(creditTxn);
    }

    public List<TransactionEntity> getAllTransactions(Long accountId) {
        return txnRepo.findByAccountIdOrderByTxnTimeDesc(accountId);
    }

    
}
