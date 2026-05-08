
	package com.example.NewBanking1.entity;

	import java.time.LocalDateTime;

	import jakarta.persistence.Entity;
	import jakarta.persistence.GeneratedValue;
	import jakarta.persistence.GenerationType;
	import jakarta.persistence.Id;
	import jakarta.persistence.Table;

	@Entity
	@Table(name = "transactions")
	public class TransactionEntity {

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    private Long accountId;

	    private String type;

	    private Double amount;

	    private Double balanceAfter;

	    private String remarks;

	    private LocalDateTime txnTime;

	    public Long getId() {
	        return id;
	    }

	    public void setId(Long id) {
	        this.id = id;
	    }

	    public Long getAccountId() {
	        return accountId;
	    }

	    public void setAccountId(Long accountId) {
	        this.accountId = accountId;
	    }

	    public String getType() {
	        return type;
	    }

	    public void setType(String type) {
	        this.type = type;
	    }

	    public Double getAmount() {
	        return amount;
	    }

	    public void setAmount(Double amount) {
	        this.amount = amount;
	    }

	    public Double getBalanceAfter() {
	        return balanceAfter;
	    }

	    public void setBalanceAfter(Double balanceAfter) {
	        this.balanceAfter = balanceAfter;
	    }

	    public String getRemarks() {
	        return remarks;
	    }

	    public void setRemarks(String remarks) {
	        this.remarks = remarks;
	    }

	    public LocalDateTime getTxnTime() {
	        return txnTime;
	    }

	    public void setTxnTime(LocalDateTime txnTime) {
	        this.txnTime = txnTime;
	    }
	}
