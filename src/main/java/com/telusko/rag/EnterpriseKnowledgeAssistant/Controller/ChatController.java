package com.telusko.rag.EnterpriseKnowledgeAssistant.Controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.ChatResponse;
import com.telusko.rag.EnterpriseKnowledgeAssistant.service.ChatService;
import com.telusko.rag.EnterpriseKnowledgeAssistant.service.CurrentUserService;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
	
	private final ChatService chatService;
	
	private final CurrentUserService currentUserService;
	
	
	public ChatController(ChatService chatService,CurrentUserService currentUserService) {
		
		this.chatService=chatService;
		this.currentUserService=currentUserService;
		
	
		
	}
	
	@GetMapping
	public ChatResponse chat(@RequestParam String question,
			                      @RequestParam(required=false) UUID documentId,
			                          @RequestParam(required=false) UUID conversationId) {
		
		
		
		UUID activeConversationId=conversationId!=null?conversationId:UUID.randomUUID();
		
		UUID userId = currentUserService.getCurrentUserId();
		
		 
		
		return chatService.ask(question,documentId,activeConversationId,userId);
		
		
		
		
		
	}
	
	
	
	
	
	
	
	
	
	
	
	

}
