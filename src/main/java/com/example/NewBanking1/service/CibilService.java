package com.example.NewBanking1.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.NewBanking1.entity.newBankingEntity;
import com.example.NewBanking1.repository.newBankingRepository;

@Service
public class CibilService {

    private static final int MIN = 300;
    private static final int MAX = 900;

    @Autowired
    private newBankingRepository repo;

    private int clamp(int score) {
        return Math.max(MIN, Math.min(score, MAX));
    }

    public void onAccountCreation(newBankingEntity user) {
        user.setCibilScore(650);
    }

    public void onDeposit(newBankingEntity user, double amount) {
        int score = user.getCibilScore();

        if (amount < 5000) score += 1;
        else if (amount <= 20000) score += 3;
        else score += 5;

        if (user.getBalance() < 1000) score -= 5;

        user.setCibilScore(clamp(score));
      repo.save(user);
    }

    public void onWithdraw(newBankingEntity user, double amount) {
        int score = user.getCibilScore();

        if (amount < 5000) score -= 2;
        else if (amount <= 20000) score -= 5;
        else score -= 10;

        if (user.getBalance() < 1000) score -= 5;

        user.setCibilScore(clamp(score));
        repo.save(user);
    }

    public void onTransfer(newBankingEntity user) {
        int score = user.getCibilScore();
        score -= 3;

        if (user.getBalance() < 1000) score -= 5;

        user.setCibilScore(clamp(score));
        repo.save(user);
    }
    
    
   
}
   


