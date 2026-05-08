package com.example.NewBanking1Exceptions;

public class AccessRestricted extends RuntimeException{

	private static final long serialVersionUID = 1L;
	public AccessRestricted(String msg) {
	   super(msg);
	}

}
