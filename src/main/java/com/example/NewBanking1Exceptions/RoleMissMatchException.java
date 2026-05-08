package com.example.NewBanking1Exceptions;

public class RoleMissMatchException extends RuntimeException {
 private static final long serialVersionUID = 1L;

public RoleMissMatchException(String msg) {
	 super(msg);
 }
}
