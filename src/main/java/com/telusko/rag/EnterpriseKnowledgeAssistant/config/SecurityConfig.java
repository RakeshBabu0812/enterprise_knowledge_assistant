package com.telusko.rag.EnterpriseKnowledgeAssistant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.telusko.rag.EnterpriseKnowledgeAssistant.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
	
	
	private final UserDetailsService userDetailsService;
	
	private final PasswordEncoder passwordEncoder;
	
	private final JwtAuthenticationFilter jwtAuthenticationFilter;
	
	
	
	
	
	@Bean
	public AuthenticationManager authenticationManager() {
		
		DaoAuthenticationProvider provider=new DaoAuthenticationProvider(userDetailsService);
		
		
		provider.setPasswordEncoder(passwordEncoder);
		
		return new ProviderManager(provider);

	}
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
		
		http.csrf(csrf->csrf.disable())
		       .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
		       .authorizeHttpRequests(auth->
		                                auth.requestMatchers(
		                                		"/api/auth/register",
		                                        "/api/auth/login"
		                                		
		                                		).permitAll()
		                                  .anyRequest().authenticated()
		                                
		                                )
		       .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
		       .exceptionHandling(exception -> exception
		    		    .authenticationEntryPoint(
		    		        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
		    		    )
		    		);
		
		
		       
		return http.build();
		
		       
		       
		
		
		
		
		
		
		
		
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	

}
