package com.telusko.rag.EnterpriseKnowledgeAssistant.service;



import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;


@Service
public class JwtService {
	
	private final SecretKey signingKey;
	
	private final long jwtExpiration;
	
	public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration}") long jwtExpiration) {
		
		
	    
		 this.signingKey=Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));

		this.jwtExpiration=jwtExpiration;
		
		
	}
	
	public String generateToken(UserDetails userDetails) {
		
		Date now=new Date();
		
		
		return Jwts.builder()
				         .subject(userDetails.getUsername())
				         .issuedAt(now)
				         .expiration(new Date(now.getTime()+jwtExpiration))
				         .signWith(signingKey)
				         .compact();
		

		
	}
	
	public String extractEmail(String token) {
		
		return extractAllClaims(token).getSubject();
		 
		
		
	}
	
	public boolean isTokenValid(String token,UserDetails userDetails) {
		
		try {
			String email=extractEmail(token);
			
			return email.equals(userDetails.getUsername())
					 && extractAllClaims(token).getExpiration().after(new Date());
		
		}
		catch(RuntimeException ex) {
			
			return false;
			
		}
		
		
		
	}
	
	private Claims extractAllClaims(String token) {
		
		return Jwts.parser()
				    .verifyWith(signingKey)
				    .build()
				    .parseSignedClaims(token)
				    .getPayload();
		
		
		
		
		
		
		
		
	}
	
	
	
	
	

}
