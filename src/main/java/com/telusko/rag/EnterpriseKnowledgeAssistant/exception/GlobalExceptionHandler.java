package com.telusko.rag.EnterpriseKnowledgeAssistant.exception;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	
	
	
	
	private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
	
	
	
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
	
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidationException(
	        MethodArgumentNotValidException ex,
	        HttpServletRequest request) {

	    String message = ex.getBindingResult()
	            .getFieldErrors()
	            .stream()
	            .map(error -> error.getField() + ": " + error.getDefaultMessage())
	            .collect(Collectors.joining(", "));

	    return buildError(
	            HttpStatus.BAD_REQUEST,
	            message,
	            request.getRequestURI()
	    );
	}
	
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleGeneralException(
			                                     Exception ex,
			                                     HttpServletRequest request
			                                      ){
		
		log.error("Unexpected error occurred while processing request: {}",
		        request.getRequestURI(), ex);
		
		return buildError(
				   HttpStatus.INTERNAL_SERVER_ERROR,
				   "An unexpected error occurred.",
				   request.getRequestURI()
				
				);
	
	}
	
	
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidRequestBody(
	        HttpMessageNotReadableException ex,
	        HttpServletRequest request) {

	    return buildError(
	            HttpStatus.BAD_REQUEST,
	            "Invalid or malformed request body.",
	            request.getRequestURI()
	    );
	}
	
	
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiErrorResponse> handleTypeMismatch(
			   MethodArgumentTypeMismatchException ex,
			   HttpServletRequest request
			){
		
		
		return buildError(
				HttpStatus.BAD_REQUEST,
				"Invalid value for parameter: " + ex.getName(),
				request.getRequestURI()
				
				);
		
		
		
		
		
		
	}
	
	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiErrorResponse> handleMissingParameter(
	        MissingServletRequestParameterException ex,
	        HttpServletRequest request) {

	    return buildError(
	            HttpStatus.BAD_REQUEST,
	            "Missing required parameter: " + ex.getParameterName(),
	            request.getRequestURI()
	    );
	}
	
	
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ApiErrorResponse> handleMaxUploadSize(
			
			MaxUploadSizeExceededException ex,
			HttpServletRequest request
			){
		
		return buildError(
				HttpStatus.PAYLOAD_TOO_LARGE,
				 "Uploaded file exceeds the maximum allowed size of 10 MB.",
		            request.getRequestURI()
				);
		
		
		
	}
	
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleResourceNotFound(
	        NoResourceFoundException ex,
	        HttpServletRequest request) {

	    return buildError(
	            HttpStatus.NOT_FOUND,
	            "The requested API endpoint was not found.",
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
