package com.telusko.rag.EnterpriseKnowledgeAssistant.exception;

import java.time.LocalDateTime;

public record ApiErrorResponse(
		LocalDateTime timeStamp,
		int status,
		String error,
		String message,
		String path
	
		) {
	
	 
	
	
	
	
	
	
	

}
