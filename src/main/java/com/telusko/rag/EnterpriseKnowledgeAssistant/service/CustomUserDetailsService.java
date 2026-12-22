package com.telusko.rag.EnterpriseKnowledgeAssistant.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.telusko.rag.EnterpriseKnowledgeAssistant.entity.User;
import com.telusko.rag.EnterpriseKnowledgeAssistant.repository.UserRepository;

import lombok.RequiredArgsConstructor;



@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService{
	
	private final UserRepository userRepository;
	
	
	@Override
	public UserDetails loadUserByUsername(String email)throws UsernameNotFoundException{
		
		
		User user=userRepository.findByEmail(email)
				                .orElseThrow(()->new UsernameNotFoundException(
				                		 "User not found with email: " + email
				                		));
		
		
		return org.springframework.security.core.userdetails.User.
				                             withUsername(user.getEmail())
				                             .password(user.getPassword())
				                             .authorities("ROLE_USER")
				                             .build();
		
		
		
		
		
		
		
		
		
		
	}
	

	
	
}
