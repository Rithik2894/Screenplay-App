package com.example.screenwriting.screenplay.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
	
	
	@ExceptionHandler(ScreenplayNotFoundException.class)
	public ResponseEntity<Map<String,String>> handleScreenplayNotFoundException(ScreenplayNotFoundException ex){
		Map<String, String> errorResponse = new HashMap<>();
		
		errorResponse.put("error", "Screenplay Not Found");
		errorResponse.put("Tip", ex.getMessage());
		
		return new ResponseEntity<>(errorResponse,HttpStatus.NOT_FOUND);
		
	}
	
	@ExceptionHandler(UserIsNotAuthorizedException.class)
	public ResponseEntity<Map<String,String>> handleUserIsNotAuthorizedException(UserIsNotAuthorizedException ex){
		Map<String, String> errorResponse = new HashMap<>();
		
		errorResponse.put("error", "UnAuthorized Access");
		errorResponse.put("Tip", ex.getMessage());
		
		return new ResponseEntity<>(errorResponse,HttpStatus.UNAUTHORIZED);
		
	}
	
	@ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Internal Server Error");
        errorResponse.put("message", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
	
	

}
