package com.telusko.rag.EnterpriseKnowledgeAssistant.service;

import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentIngestionStatusService {
	
	
	
	private final JdbcTemplate jdbcTemplate;
	
	public DocumentIngestionStatusService(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate=jdbcTemplate;
	}
	
	
	
	@Transactional(propagation=Propagation.REQUIRES_NEW)
	public void markProcessing(UUID documentId,String fileName,String currentHash) {
		
		jdbcTemplate.update(
				
				"""
				INSERT INTO document_ingestion(document_id,file_name,file_hash,status)
				VALUES(?,?,?,'PROCESSING')
				ON CONFLICT(file_name)
				  DO UPDATE SET
				        status='PROCESSING',
				        error_message=NULL
				    
				""",
				documentId,
				fileName,
				currentHash
				);
		
		
	}
	
	
	@Transactional
	public void markCompleted(UUID documentId,String fileName,String fileHash) {
		
		jdbcTemplate.update(
				"""
				INSERT INTO document_ingestion(
				document_id,file_name,file_hash,status,ingested_at
				)
				VALUES(?,?,?,'COMPLETED',CURRENT_TIMESTAMP)
				ON CONFLICT(file_name)
				DO UPDATE SET 
				    document_id=EXCLUDED.document_id,
				    file_hash=EXCLUDED.file_hash,
				    status='COMPLETED',
				    error_message=NULL,
				    ingested_at=CURRENT_TIMESTAMP
				    
				""",
				documentId,
				fileName,
				fileHash
				);
		
		
		
	}
	
	@Transactional(propagation=Propagation.REQUIRES_NEW)
	public void markFailed(String fileName,String errorMessage) {
		
		jdbcTemplate.update(
				
				"""
				UPDATE document_ingestion
				SET status='FAILED',
				error_message=?
				WHERE file_name=?
				
				""",
				errorMessage,fileName
				);
		
		
		
		
	}
	
	
	
	
	
	
	
	
	

}
