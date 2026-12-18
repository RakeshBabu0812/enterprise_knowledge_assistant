package com.telusko.rag.EnterpriseKnowledgeAssistant.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiErrorResponse> handleIllegalArgument(
			                                      IllegalArgumentException ex,
			                                      HttpServletRequest request
			){
		
		
		return buildError(
				HttpStatus.BAD_REQUEST,
				ex.getMessage(),
				request.getRequestURI()
				);
		 
	}
	
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleGeneralException(
			                                     Exception ex,
			                                     HttpServletRequest request
			                                      ){
		
		
		return buildError(
				   HttpStatus.INTERNAL_SERVER_ERROR,
				   ex.getMessage(),
				   request.getRequestURI()
				
				);
		
		
		
		
	}
	
	
	
	
	
	private ResponseEntity<ApiErrorResponse> buildError(
			                       HttpStatus status,
			                       String message,
			                       String path){
		
		ApiErrorResponse response=new ApiErrorResponse(
				                            LocalDateTime.now(),
				                            status.value(),
				                            status.getReasonPhrase(),
				                            message,
				                            path
				                            );
		
		return ResponseEntity.status(status).body(response);
		
		
		
		
		
		
	}
	
	
	
	

}
