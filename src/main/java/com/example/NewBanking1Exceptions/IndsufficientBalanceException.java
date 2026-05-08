package com.example.NewBanking1Exceptions;


public class IndsufficientBalanceException extends RuntimeException{

	private static final long serialVersionUID = 1L;

	public IndsufficientBalanceException(String msg) {
		super(msg);
		
	}
 
}
