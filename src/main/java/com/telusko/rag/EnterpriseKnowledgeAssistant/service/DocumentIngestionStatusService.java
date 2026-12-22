package com.telusko.rag.EnterpriseKnowledgeAssistant.service;

import java.util.Optional;
import java.util.List;

import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.DocumentIngestionHistoryResponse;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.DocumentIngestionStatusResponse;
import com.telusko.rag.EnterpriseKnowledgeAssistant.dto.PagedResponse;

@Service
public class DocumentIngestionStatusService {
	
	
	
	private final JdbcTemplate jdbcTemplate;
	
	public DocumentIngestionStatusService(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate=jdbcTemplate;
	}
	
	
	
	@Transactional(propagation=Propagation.REQUIRES_NEW)
	public void markProcessing(UUID documentId,String fileName,String currentHash,UUID userId) {
		
		jdbcTemplate.update("""
			    INSERT INTO document_ingestion(
			        document_id, file_name, file_hash, status, user_id
			    )
			    VALUES(?,?,?,'PROCESSING',?)
			    ON CONFLICT(user_id, file_name)
			    DO UPDATE SET
			        status = 'PROCESSING',
			        error_message = NULL
			    """,
			    documentId,
			    fileName,
			    currentHash,
			    userId
			);
		
	}
	
	
	@Transactional
	public void markCompleted(UUID documentId,String fileName,String fileHash,UUID userId) {
		
		jdbcTemplate.update("""
			    INSERT INTO document_ingestion(
			        document_id, file_name, file_hash, status, ingested_at, user_id
			    )
			    VALUES(?,?,?,'COMPLETED',CURRENT_TIMESTAMP,?)
			    ON CONFLICT(user_id, file_name)
			    DO UPDATE SET
			        document_id = EXCLUDED.document_id,
			        file_hash = EXCLUDED.file_hash,
			        status = 'COMPLETED',
			        error_message = NULL,
			        ingested_at = CURRENT_TIMESTAMP
			    """,
			    documentId,
			    fileName,
			    fileHash,
			    userId
			);
		
		
		
	}
	
	@Transactional(propagation=Propagation.REQUIRES_NEW)
	public void markFailed(String fileName,String errorMessage,UUID userId) {
		
		jdbcTemplate.update("""
			    UPDATE document_ingestion
			    SET status = 'FAILED',
			        error_message = ?
			    WHERE file_name = ?
			      AND user_id = ?
			    """,
			    errorMessage,
			    fileName,
			    userId
			);
		
		
		
		
		
	}
	
	public Optional<DocumentIngestionStatusResponse> getStatus(UUID documentId,UUID userId){
		
		List<DocumentIngestionStatusResponse> results=jdbcTemplate.query(
				
				"""
				SELECT document_id,file_name,status,error_message
				FROM document_ingestion
				WHERE document_id=?
				AND 
				user_id=?
			
				""",
				(rs,rowNum)-> new DocumentIngestionStatusResponse(
						
						rs.getObject("document_id",UUID.class),
						rs.getString("file_name"),
						rs.getString("status"),
						rs.getString("error_message")	
						)
				,
				documentId,
				userId

				);
		
		
		
		return results.stream().findFirst();
		
		
		
		
		
	}
	
	
	@Transactional(propagation=Propagation.REQUIRES_NEW)
	public UUID startAttempt(UUID documentId,String fileName,String fileHash) {
		
		UUID attemptId=UUID.randomUUID();
		
		jdbcTemplate.update("""
				
				INSERT INTO document_ingestion_history(
				  attempt_id,
				  document_id,
				  file_name,
				  file_hash,
				  status,
				  started_at
				
				)
				VALUES(?,?,?,?,'PROCESSING',clock_timestamp())
				""",
				attemptId,
				documentId,
				fileName,
				fileHash

				);
		
		return attemptId;
	
	}
	
	
	@Transactional
	public void completeAttempt(UUID attemptId) {
		
		jdbcTemplate.update("""
				
				UPDATE document_ingestion_history
				SET status='COMPLETED',
				    completed_at=clock_timestamp()
				 WHERE attempt_id=?
			
				""",attemptId);
		
		
		
	}
	
	@Transactional(propagation=Propagation.REQUIRES_NEW)
	public void failAttempt(UUID attemptId,String errorMessage) {
		
		jdbcTemplate.update("""
				UPDATE document_ingestion_history
				SET status='FAILED',
				    error_message=?,
				     completed_at=clock_timestamp()
				 WHERE attempt_id=?
				""",errorMessage,attemptId);
		
		
	}
	
	
	public  PagedResponse<DocumentIngestionHistoryResponse> getIngestionHistory(
			                                      UUID documentId,int page,int size,UUID userId){
		
		
		
		if(page<0 || size<=0 || size>100) {
			
			throw new IllegalArgumentException("Invalid Pagination Parameters");
			
			
		}
		
		Long totalElements=jdbcTemplate.queryForObject(
				"""
				SELECT COUNT(*)
    FROM document_ingestion_history h
    WHERE h.document_id = ?
      AND EXISTS (
          SELECT 1
          FROM document_ingestion d
          WHERE d.document_id = h.document_id
            AND d.user_id = ?
      )
				""",
				Long.class,
				documentId,
				userId
				);
	
				
		
		int offset=page*size;
		
		
		
		
		
		
		List<DocumentIngestionHistoryResponse> history=jdbcTemplate.query("""
				
			SELECT
        h.attempt_id,
        h.document_id,
        h.file_name,
        h.status,
        h.error_message,
        h.started_at,
        h.completed_at
    FROM document_ingestion_history h
    WHERE h.document_id = ?
      AND EXISTS (
          SELECT 1
          FROM document_ingestion d
          WHERE d.document_id = h.document_id
            AND d.user_id = ?
      )
    ORDER BY h.started_at DESC
    LIMIT ? OFFSET ?
    
        """,
	(rs,rowNUM)-> new DocumentIngestionHistoryResponse(
			
			 rs.getObject("attempt_id", UUID.class),
	            rs.getObject("document_id", UUID.class),
	            rs.getString("file_name"),
	            rs.getString("status"),
	            rs.getString("error_message"),
	            rs.getTimestamp("started_at").toLocalDateTime(),
	            rs.getTimestamp("completed_at") != null
	                ? rs.getTimestamp("completed_at").toLocalDateTime()
	                : null
			
			
			),
	documentId,
	userId,
	size,
	offset
		
				);
		
		int totalPages=(int)Math.ceil((double)totalElements/size);
		
		return new PagedResponse<>(
				history,
				page,
				size,
				totalElements,
				totalPages,
				page+1<totalPages,
				page>0

				);
		
		
		
		
		
		
		
		
		
		
	}
	
	
	
	
	
	
	
	

}
