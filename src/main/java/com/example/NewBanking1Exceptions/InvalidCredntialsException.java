package com.example.NewBanking1Exceptions;

public class InvalidCredntialsException extends RuntimeException{
    private static final long serialVersionUID = 1L;

	public InvalidCredntialsException(String msg) {
    	super(msg);
    }
}
