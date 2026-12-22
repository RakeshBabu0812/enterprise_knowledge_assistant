package com.telusko.rag.EnterpriseKnowledgeAssistant.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.AuthResponse;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.LoginRequest;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.RegisterRequest;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.UserResponse;
import com.telusko.rag.EnterpriseKnowledgeAssistant.entity.User;
import com.telusko.rag.EnterpriseKnowledgeAssistant.repository.UserRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AuthService {
	
	private final UserRepository userRepository;
	
	private final PasswordEncoder passwordEncoder;
	
	private final AuthenticationManager authenticationManager;
	
	private final CustomUserDetailsService userDetailsService;
	
	private final JwtService jwtService;
	
	
	public UserResponse register(RegisterRequest request) {
		
		if(userRepository.existsByEmail(request.email())) {
			
			throw new IllegalArgumentException( "Email is already registered");
		}
		
		
		 User user = User.builder()
	                .name(request.name())
	                .email(request.email())
	                .password(passwordEncoder.encode(request.password()))
	                .build();	 
		 
		 User savedUser = userRepository.save(user);

	        return new UserResponse(
	                savedUser.getId(),
	                savedUser.getName(),
	                savedUser.getEmail()
	        );
	        
	        
		
		
		
		
		
		
	}
	
	  public AuthResponse login(LoginRequest request) {
		  
		  authenticationManager.authenticate(
	                new UsernamePasswordAuthenticationToken(
	                        request.email(),
	                        request.password()
	                )
	        );
		  
		  
		  UserDetails userDetails =
	                userDetailsService.loadUserByUsername(request.email());

	        String token = jwtService.generateToken(userDetails);
	        
	        
	        User user = userRepository.findByEmail(request.email())
	                .orElseThrow(() ->
	                        new IllegalArgumentException("User not found")
	                );
	        
	        return new AuthResponse(
	                user.getId(),
	                user.getName(),
	                user.getEmail(),
	                token,
	                "Bearer"
	        );
	        
	        
	        
	        

		  
	  }
	
	
	
	
	
	
	
	

}
