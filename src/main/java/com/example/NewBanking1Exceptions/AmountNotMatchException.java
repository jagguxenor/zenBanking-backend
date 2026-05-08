package com.example.NewBanking1Exceptions;

public class AmountNotMatchException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	public AmountNotMatchException(String msg) {
		super(msg);
	}

}
