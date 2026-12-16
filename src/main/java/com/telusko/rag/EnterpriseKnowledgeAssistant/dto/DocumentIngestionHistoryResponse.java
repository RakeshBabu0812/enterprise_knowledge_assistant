package com.telusko.rag.EnterpriseKnowledgeAssistant.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record DocumentIngestionHistoryResponse(
		UUID attemptId,
		UUID documentId,
		String fileName,
		String status,
		String errorMessage,
		LocalDateTime startedAt,
		LocalDateTime completedAt
		
		) {

}
