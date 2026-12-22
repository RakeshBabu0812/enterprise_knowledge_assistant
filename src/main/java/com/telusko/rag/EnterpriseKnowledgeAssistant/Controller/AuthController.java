package com.telusko.rag.EnterpriseKnowledgeAssistant.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.AuthResponse;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.LoginRequest;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.RegisterRequest;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.UserResponse;
import com.telusko.rag.EnterpriseKnowledgeAssistant.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	
	
	private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
          @Valid  @RequestBody RegisterRequest request) {

        UserResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
          @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
    
    
    
    

	
	
	
	
	
	
	

}
