package com.telusko.rag.EnterpriseKnowledgeAssistant.service;

import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.telusko.rag.EnterpriseKnowledgeAssistant.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CurrentUserService {
	
	
	private final UserRepository userRepository;
	
	public UUID getCurrentUserId() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"))
                .getId();
    }
	
	
	
	
	
	
	
	
	
	
	

}
