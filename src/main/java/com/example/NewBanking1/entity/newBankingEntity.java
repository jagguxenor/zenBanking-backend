package com.example.NewBanking1.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="new_Banking")
public class newBankingEntity {
@Column
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
@Column
private String name;
@Column
private Double balance;
@Column
private Integer pin;
@Column
private String panCard;
@Column
private String role;
@Column 
private String userName;
@Column
private String password;
@Column
private String status;
@Column
private Integer count=0;
@Column
private Integer deactvatedCount=0;
@Column
private Integer otp;
@Column
private String email;
private Integer cibilScore;
private String cibilStatus;


public Integer getCibilScore() {
	return cibilScore;
}
public void setCibilScore(Integer cibilScore) {
	this.cibilScore = cibilScore;
}
public String getEmail() {
	return email;
}
public void setEmail(String email) {
	this.email = email;
}
public Integer getOtp() {
	return otp;
}
public void setOtp(Integer otp) {
	this.otp = otp;
}
public Integer getDeactvatedCount() {
	return deactvatedCount;
}
public void setDeactvatedCount(Integer deactvatedCount) {
	this.deactvatedCount = deactvatedCount;
}
public Integer getCount() {
	return count;
}
public void setCount(Integer count) {
	this.count = count;
}
public String getStatus() {
	return status;
}
public void setStatus(String status) {
	this.status = status;
}
public String getRole() {
	return role;
}
public void setRole(String role) {
	this.role = role;
}
public String getUserName() {
	return userName;
}
public void setUserName(String userName) {
	this.userName = userName;
}
public String getPassword() {
	return password;
}
public void setPassword(String password) {
	this.password = password;
}

public String getPanCard() {
	return panCard;
}
public void setPanCard(String panCard) {
	this.panCard = panCard;
}
public Integer getPin() {
	return pin;
}
public void setPin(Integer pin) {
	this.pin = pin;
}
public Long getId() {
	return id;
}
public void setId(Long id) {
	this.id = id;
}
public String getName() {
	return name;
}
public void setName(String name) {
	this.name = name;
}
public double getBalance() {
	return balance;
}
public void setBalance(Double balance) {
	this.balance = balance;
}
public String getCibilStatus() {
    return cibilStatus;
}

public void setCibilStatus(String cibilStatus) {
    this.cibilStatus = cibilStatus;
}

public newBankingEntity( String name, Double balance, Integer pin, String panCard, String role, String userName,
		String password, String status, Integer count, Integer deactvatedCount, Integer otp, String email,
		Integer cibilScore) {
	super();
	
	this.name = name;
	this.balance = balance;
	this.pin = pin;
	this.panCard = panCard;
	this.role = role;
	this.userName = userName;
	this.password = password;
	this.status = status;
	this.count = count;
	this.deactvatedCount = deactvatedCount;
	this.otp = otp;
	this.email = email;
	this.cibilScore = cibilScore;
}
public newBankingEntity() {
	super();
	
}





}
