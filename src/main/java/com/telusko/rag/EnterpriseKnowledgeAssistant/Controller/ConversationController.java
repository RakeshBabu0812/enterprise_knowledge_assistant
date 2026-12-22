package com.telusko.rag.EnterpriseKnowledgeAssistant.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.ConversationMessage;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.ConversationSummary;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.PagedResponse;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.RenameConversationRequest;
import com.telusko.rag.EnterpriseKnowledgeAssistant.service.ChatService;
import com.telusko.rag.EnterpriseKnowledgeAssistant.service.CurrentUserService;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {
	
	
	
	private final ChatService chatService;
	
	private final CurrentUserService currentUserService;
	
	
	public ConversationController(ChatService chatService,CurrentUserService currentUserService) {
		
		this.chatService=chatService;
		this.currentUserService=currentUserService;
		
	}
	
	@GetMapping("/{conversationId}/messages")
	public List<ConversationMessage> getConversationHistory(@PathVariable UUID conversationId){
		
		UUID userId = currentUserService.getCurrentUserId();
		
		
		return chatService.getConversationHistory(conversationId,userId);
		
	}
	
	@GetMapping
	public ResponseEntity<PagedResponse<ConversationSummary>> getAllConversations(@RequestParam(defaultValue="0") int page,
			                                           @RequestParam(defaultValue="10") int size,
			                                           @RequestParam(required=false) String search,
			                        
			                                           @RequestParam(defaultValue="false") boolean archived){
		
		UUID userId = currentUserService.getCurrentUserId();
		
		if(page<0  || size<=0  || size>100) {
			
			return ResponseEntity.badRequest().build();
			
			
		}
		
		
		return ResponseEntity.ok(
				chatService.getAllConversations(page,size,search,archived,userId)
				);
		
		
	}
	
	@DeleteMapping("/{conversationId}")
	public ResponseEntity<Void> deleteConversation(@PathVariable UUID conversationId){
		
		UUID userId = currentUserService.getCurrentUserId();
		
		
		boolean deleted=chatService.deleteConversation(conversationId,userId);
		
		if(!deleted) {
			
			return ResponseEntity.notFound().build();
		
		}
		
		return ResponseEntity.noContent().build();
	
	}
	
	
	@PatchMapping("/{conversationId}/title")
	public ResponseEntity<Void> renameConversation(
			
			@PathVariable UUID conversationId,
			@RequestBody RenameConversationRequest request
			
			){
		
		UUID userId = currentUserService.getCurrentUserId();
		
		
		if(request.title()==null || request.title().isBlank() || request.title().length()>255) {
			
			return ResponseEntity.badRequest().build();
			
		}
		
		boolean updated=chatService.renameConversation(conversationId,request.title(),userId);
		
		
		if(!updated) {
			return ResponseEntity.notFound().build();
		}
		
		return ResponseEntity.noContent().build();
		
	
	}
	
	
	
	@PatchMapping("/{conversationId}/archive")
	public ResponseEntity<Void> archiveConversation(@PathVariable UUID conversationId){
		
		UUID userId = currentUserService.getCurrentUserId();
		
		boolean archived=chatService.archiveConversation(conversationId,userId);
		
		if(!archived) {
			return ResponseEntity.notFound().build();
		}
		
		return ResponseEntity.noContent().build();
		
	
	}
	
	@PatchMapping("/{conversationId}/restore")
	public ResponseEntity<Void> restoreConversation(@PathVariable UUID conversationId){
		
		UUID userId = currentUserService.getCurrentUserId();
		
		
		boolean restored=chatService.restoreConversation(conversationId,userId);
		
		if(!restored) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.noContent().build();
		
		
		
		
		
		
	}
	
	
	

}
