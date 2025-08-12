package com.example.screenwriting.screenplay.exception;

public class UserIsNotAuthorizedException extends RuntimeException {
	
	public UserIsNotAuthorizedException(String message) {
		super(message);
	}

}
