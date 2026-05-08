package com.example.NewBanking1.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.NewBanking1.entity.newBankingEntity;
import com.example.NewBanking1.service.mailService;
import com.example.NewBanking1.service.newBankinkingServiceInterface;


@RestController
@RequestMapping("/api")
public class BankingController {

	@Autowired
	private newBankinkingServiceInterface bs;
	@Autowired
	private mailService ms;
	
		
		@Autowired
		private PasswordEncoder pwdEncoder;
		@Autowired
		private AuthenticationManager am;

	

	// Creates a new bank account
	@PostMapping("/create")
	public newBankingEntity createAccount(@RequestBody newBankingEntity be) {
		

		return bs.newAccount(be);
		
	}

	// Fetches all bank accounts
	@GetMapping("/find")
	public List<newBankingEntity> getAllUsers() {
		return bs.getAllUsers();
	}

	// Fetches a single account by ID
	@GetMapping("/findUser/{id}")
	public newBankingEntity getUserById(@PathVariable Long id) {
		return bs.getUserById(id);
	}

	// Sets or updates PIN for an account
	@PutMapping("/setPin/{id}")
	public newBankingEntity setPin(@PathVariable Long id, @RequestBody newBankingEntity be) {
		return bs.setYourPin(id, be.getPin());
	}

	// Deposits money into an account
	@PutMapping("/deposit/{id}")
	public newBankingEntity deposit(@PathVariable Long id, @RequestBody newBankingEntity be) {
		return bs.deposit(id, be.getPin(), be.getBalance());
	}

	// Withdraws money from an account
	@PutMapping("/withdraw/{id}")
	public newBankingEntity withdraw(@PathVariable Long id, @RequestBody newBankingEntity be) {
		return bs.withdraw(id, be.getPin(), be.getBalance());
	}

	// Transfers money from one account to another
	@PutMapping("/transfer/{senderId}/{recieverId}")
	public newBankingEntity transfer(@PathVariable Long senderId,
	                                 @PathVariable Long recieverId,
	                                 @RequestBody newBankingEntity be) {
		return bs.oneToOneTransaction(senderId, recieverId, be.getPin(), be.getBalance());
	}

	// Deletes a bank account
	@DeleteMapping("/delete/{acNumber}")
	public void deleteBYid(@PathVariable Long acNumber, @RequestBody newBankingEntity be) {
		bs.deletebyRole(acNumber, be);
	}

	// Deactivates an account (changes status)
	@PutMapping("/status/{id}")
	public String setyourStatus(@PathVariable Long id) {
		return bs.setYourStatus(id);
	}

	// Reactivates a deactivated account
	@PutMapping("/reActivate/{id}")
	public String ReactivateAccount(@PathVariable Long id, @RequestBody newBankingEntity be) {
		return bs.ReactivatingAccount(id, be);
	}

	// Permanently deactivates an account
	@PutMapping("/deactvate/{id}")
	public void perminentlyDeactivate(@PathVariable Integer id) {
	}

	// Sends OTP to the registered user
	@PutMapping("/sendOtp/{id}")
	public String sendotp(@PathVariable Long id) {
		 ms.sendOtpToUser(id);
		 return "otpSent Successfully";
	}

	// Withdraws money using OTP authentication
	@PutMapping("/otpWithDraw/{id}")
	public double otpWithdraw(@PathVariable Long id, @RequestBody newBankingEntity be) {
		return bs.WithdrawWithOtp(id, be);
	}
	@PutMapping("/miniStatement/{id}")
	public String sendMiniStatement(@PathVariable Long id) {
	    newBankingEntity user = bs.getUserById(id);
	    ms.sendMiniStatementPdf(user);
	    return "Mini statement sent to registered email";
	}
	@PutMapping("/cibil/{id}")
	public String sendCibilReport(@PathVariable Long id) {
	    bs.sendCibilReport(id);
	    return "CIBIL report sent to registered email";
	}


}

