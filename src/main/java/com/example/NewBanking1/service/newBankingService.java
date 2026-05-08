package com.example.NewBanking1.service;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.NewBanking1.entity.InactiveDeactiveEntity;
import com.example.NewBanking1.entity.newBankingEntity;
import com.example.NewBanking1Exceptions.*;
import com.example.NewBanking1.repository.newBankingRepository;

@Service
public class newBankingService implements newBankinkingServiceInterface, UserDetailsService {

    // Repository for user/account operations
    @Autowired
    private newBankingRepository br;

    // Password encoder for hashing passwords
    @Autowired
    private PasswordEncoder pwEncoder;

    // Mail service for alerts & notifications
    @Autowired
    private mailService mailService;
    
    @Autowired
    private CibilService cibilService;
    @Autowired
    private PdfService pdfService;



    // Transaction service for storing transactions
    @Autowired
    private TransactionService transactionService;

    // Entity to track inactive/deactivated accounts
    private final InactiveDeactiveEntity inactivedeactive = new InactiveDeactiveEntity();

    // Fetch user or throw exception
    private newBankingEntity getUser(Long id) {
        return br.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    // Validate transaction PIN
    private boolean pinValidation(newBankingEntity user, Integer pin) {
        return user.getPin() != null && pin != null && user.getPin().equals(pin);
    }

    // ================= ACCOUNT CREATION =================

    @Override
    public newBankingEntity newAccount(newBankingEntity user) {
        // Encrypt password before saving
    	 newBankingEntity saved = br.save(user);

    	    mailService.sendWelcomeMail(saved);
               return saved;
    }

    // Fetch all users
    @Override
    public List<newBankingEntity> getAllUsers() {
        return br.findAll();
    }

    // Fetch user by ID
    @Override
    public newBankingEntity getUserById(Long id) {
        return getUser(id);
    }

    // ================= PIN =================

    @Override
    @Transactional
    public newBankingEntity setYourPin(Long id, Integer pin) {
        newBankingEntity user = getUser(id);

        // Set PIN
        user.setPin(pin);
        newBankingEntity saved = br.save(user);

        // Send PIN confirmation mail
        mailService.sendPinSetMail(saved);
        return saved;
    }

    // ================= DEPOSIT =================

    @Override
    @Transactional
    public newBankingEntity deposit(Long id, Integer pin, Double amount) {
        newBankingEntity user = getUser(id);

        // Validate PIN
        if (!pinValidation(user, pin)) {
            throw new InvalidPinException("Invalid PIN");
        }

        // Validate amount
        if (amount == null || amount <= 0) {
            throw new AmountNotMatchException("Invalid amount");
        }

        // Update balance
        user.setBalance(user.getBalance() + amount);
        cibilService.onDeposit(user, amount);
        br.save(user);

        // Record transaction
        transactionService.recordCredit(
                user.getId(),
                amount,
                user.getBalance(),
                "Cash Deposit"
        );

        // Send mail
        mailService.sendDepositMail(user, amount);

        return user;
    }

    // ================= WITHDRAW =================

    @Override
    @Transactional
    public newBankingEntity withdraw(Long id, Integer pin, Double amount) {
        newBankingEntity user = getUser(id);

        // Validate PIN
        if (!pinValidation(user, pin)) {
            throw new InvalidPinException("Invalid PIN");
        }

        // Validate balance
        if (amount == null || amount <= 0 || user.getBalance() - 500 < amount) {
            throw new IndsufficientBalanceException("Insufficient balance");
        }

        // Deduct balance
        user.setBalance(user.getBalance() - amount);
        cibilService.onWithdraw(user, amount);
        br.save(user);

        // Record transaction
        transactionService.recordDebit(
                user.getId(),
                amount,
                user.getBalance(),
                "Cash Withdrawal"
        );

        // Send mail
        mailService.sendWithdrawMail(user, amount);

        return user;
    }

    // ================= TRANSFER =================

    @Override
    @Transactional
    public newBankingEntity oneToOneTransaction(Long senderId,
                                                Long receiverId,
                                                Integer pin,
                                                Double amount) {

        newBankingEntity sender = getUser(senderId);
        newBankingEntity receiver = getUser(receiverId);

        // Validate PIN
        if (!pinValidation(sender, pin)) {
            throw new InvalidPinException("Invalid PIN");
        }

        // Validate balance
        if (amount == null || amount <= 0 || sender.getBalance() - 500 < amount) {
            throw new IndsufficientBalanceException("Insufficient balance");
        }

        // Update balances
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

//cibilService.onTransfer(sender, amount);
        br.save(sender);
        br.save(receiver);

        // Record transaction for both users
        transactionService.recordTransfer(
                sender.getId(),
                receiver.getId(),
                amount,
                sender.getBalance(),
                receiver.getBalance()
        );

        // Send mails
        mailService.sendTransferDebitMail(sender, receiver, amount);
        mailService.sendTransferCreditMail(receiver, sender, amount);

        return sender;
    }

    // ================= ACCOUNT STATUS =================

    @Override
    @Transactional
    public String setYourStatus(Long id) {
        newBankingEntity user = getUser(id);

        // Toggle status
        if ("active".equalsIgnoreCase(user.getStatus())) {
            user.setStatus("inactive");
            user.setCount(user.getCount() + 1);
            inactivedeactive.setInactive(user.getId());
        } else {
            user.setStatus("active");
        }

        // Deactivate if limit exceeded
        if (user.getCount() >= 3) {
            user.setStatus("deactivated");
            user.setDeactvatedCount(user.getDeactvatedCount() + 1);
            throw new AccessRestricted("Your account is deactivated");
        }

        return br.save(user).getStatus();
    }

    // ================= REACTIVATION =================

    @Transactional
    public String ReactivatingAccount(Long id, newBankingEntity body) {
        newBankingEntity user = getUser(id);

        if (deActivatePerminently(id)) {
            throw new RuntimeException("Account permanently deactivated");
        }

        // Reactivate with minimum balance
        if ("deactivated".equalsIgnoreCase(user.getStatus())) {
            if (body.getBalance() >= 50000) {
                deposit(id, body.getPin(), body.getBalance());
                user.setStatus("active");
                user.setCount(0);
            } else {
                throw new AmountNotMatchException("Minimum balance required");
            }
        }

        return br.save(user).getStatus();
    }

    // ================= DELETE =================

    public String deletebyRole(Long adminId, newBankingEntity user) {
        newBankingEntity admin = getUser(adminId);

        // Role validation
        if (!admin.getRole().equalsIgnoreCase("CEO") &&
            !admin.getRole().equalsIgnoreCase("MANAGER") &&
            !admin.getRole().equalsIgnoreCase("CASHIER")) {
            throw new RoleMissMatchException("Role mismatch");
        }

        // Credential validation
        if (!admin.getUserName().equals(user.getUserName()) ||
            !pwEncoder.matches(user.getPassword(), admin.getPassword())) {
            throw new InvalidCredntialsException("Invalid credentials");
        }

        br.deleteById(user.getId());
        return "Deleted Successfully";
    }

    // ================= OTP =================

    public Integer otp(Long id) {
        newBankingEntity user = getUser(id);

        int otp = new Random().nextInt(900000) + 100000;
        user.setOtp(otp);
        br.save(user);

        return otp;
    }

    @Transactional
    public double WithdrawWithOtp(Long id, newBankingEntity body) {
        newBankingEntity user = getUser(id);

        if (!body.getOtp().equals(user.getOtp())) {
            throw new RuntimeException("OTP does not match");
        }

        return withdraw(id, body.getPin(), body.getBalance()).getBalance();
    }
    
    public void sendCibilReport(Long userId) {

        newBankingEntity user = br.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int score = user.getCibilScore();

        boolean eligible = score >= 700;

        byte[] pdf = pdfService.generateCibilPdf(user, eligible);

        mailService.sendCibilPdfMail(user, pdf);
    }


    // ================= PERMANENT DEACTIVATION =================

    public boolean deActivatePerminently(Long id) {
        return getUser(id).getDeactvatedCount() >= 5;
    }

	@Override
	public UserDetails loadUserByUsername(String name) throws UsernameNotFoundException {
		 newBankingEntity be=br.findByName(name);
		return new User(be.getUserName(),be.getPassword(),Collections.emptyList());
	}
}
