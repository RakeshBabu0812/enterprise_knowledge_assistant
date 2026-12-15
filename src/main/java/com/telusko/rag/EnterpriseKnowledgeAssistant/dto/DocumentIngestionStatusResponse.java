package com.telusko.rag.EnterpriseKnowledgeAssistant.dto;

import java.util.UUID;

public record DocumentIngestionStatusResponse(
		
		UUID documentId,
		String fileName,
		String status,
		String errorMessage
		) {

}
