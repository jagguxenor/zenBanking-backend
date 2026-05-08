package com.example.NewBanking1.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.NewBanking1.entity.newBankingEntity;
@Service
public interface newBankinkingServiceInterface {

    // Creates a new bank account
    newBankingEntity newAccount(newBankingEntity be);

    // Sets or updates the PIN for an account
    newBankingEntity setYourPin(Long id, Integer pin);

    // Deposits money into an account after PIN validation
    newBankingEntity deposit(Long id, Integer pin, Double amount);

    // Withdraws money from an account after PIN validation
    newBankingEntity withdraw(Long id, Integer pin, Double amount);

    // Fetches all bank accounts
    List<newBankingEntity> getAllUsers();

    // Fetches a bank account by ID
    newBankingEntity getUserById(Long id);

    // Transfers money from one account to another
    newBankingEntity oneToOneTransaction(Long senderId, Long recieverId, Integer pin, Double amount);

    // Deletes a user account based on admin role and credentials
    String deletebyRole(Long adminId, newBankingEntity be);

    // Activates or deactivates an account based on status
    String setYourStatus(Long id);

    // Reactivates a deactivated account
    String ReactivatingAccount(Long id, newBankingEntity be);

    // Generates and sends OTP for a user
    Integer otp(Long id);

    // Withdraws money using OTP verification
    double WithdrawWithOtp(Long id, newBankingEntity be);

	void sendCibilReport(Long id);
}
