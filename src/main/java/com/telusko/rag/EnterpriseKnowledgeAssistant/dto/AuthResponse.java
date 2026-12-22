package com.telusko.rag.EnterpriseKnowledgeAssistant.dto;

import java.util.UUID;

public record AuthResponse(
		UUID userId,
		String name,
		String email,
		String accessToken,
		String tokenType
	
		) {

}
