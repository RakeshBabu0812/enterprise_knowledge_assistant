# System Architecture

## 1. Overview

The application is a Spring Boot REST API. A client authenticates with JWT, then uses document, chat, and conversation endpoints. PostgreSQL stores application data, ingestion metadata, and chat memory. PGVector stores document chunk embeddings. Google Gemini provides chat completions and embeddings.

## 2. Component diagram

```mermaid
flowchart TB
    C[Client / Postman]
    subgraph APP[Spring Boot Application]
      SF[Spring Security Filter Chain]
      JWT[JwtAuthenticationFilter + JwtService]
      AC[AuthController]
      DC[DocumentController]
      CC[ChatController]
      CRC[ConversationController]
      CUR[CurrentUserService]
      AS[AuthService]
      DIS[DocumentIngestionService]
      DISS[DocumentIngestionStatusService]
      CS[ChatService]
      RA[RetrievalAugmentationAdvisor]
      MA[MessageChatMemoryAdvisor]
    end
    PG[(PostgreSQL)]
    V[(PGVector vector_store)]
    GM[Google Gemini Chat Model]
    EM[Google Gemini Embedding Model]

    C --> SF --> JWT
    JWT --> AC
    JWT --> DC
    JWT --> CC
    JWT --> CRC
    AC --> AS --> PG
    AC --> AS --> GM
    DC --> CUR --> PG
    DC --> DIS
    DC --> DISS
    DIS --> DISS
    DIS --> EM --> V
    DIS --> PG
    DISS --> PG
    CC --> CUR
    CC --> CS
    CRC --> CUR
    CRC --> CS
    CS --> RA --> V
    CS --> MA --> PG
    CS --> GM
    CS --> PG
```

## 3. Main responsibilities

| Component | Responsibility |
|---|---|
| `SecurityConfig` | Stateless security configuration; permits registration and login and requires authentication for other routes |
| `JwtAuthenticationFilter` | Reads bearer tokens, validates them, and populates the security context |
| `AuthService` | Registers users with BCrypt-hashed passwords and authenticates logins |
| `JwtService` | Creates and validates signed access tokens |
| `CurrentUserService` | Resolves the authenticated user's database UUID |
| `DocumentController` | Exposes PDF upload, list, detail, delete, status, and history endpoints |
| `DocumentIngestionService` | Validates ingestion input, hashes content, serializes same-user/file ingestion, reads and splits PDFs, and writes vector chunks |
| `DocumentIngestionStatusService` | Stores document ingestion status and attempt history |
| `ChatController` | Exposes the question-answering endpoint |
| `ChatService` | Creates/validates conversations, invokes RAG and chat memory, and builds answer/source/evidence responses |
| `RetrievalAugmentationAdvisor` | Retrieves relevant vector chunks for the prompt |
| `MessageChatMemoryAdvisor` | Loads and saves messages for the active conversation |
| `ConversationController` | Exposes conversation listing, history, rename, archive, restore, and deletion |

## 4. PDF ingestion flow

```mermaid
sequenceDiagram
    participant Client
    participant DC as DocumentController
    participant DIS as DocumentIngestionService
    participant DB as PostgreSQL
    participant PDF as PDF Reader / Splitter
    participant Embed as Gemini Embedding Model
    participant VS as PGVector
    participant Status as DocumentIngestionStatusService

    Client->>DC: POST /api/documents/upload (PDF + JWT)
    DC->>DC: Validate size, filename, and PDF signature
    DC->>DIS: ingestPdf(resource, filename, userId)
    DIS->>DB: Acquire advisory transaction lock
    DIS->>DIS: Calculate SHA-256 hash
    DIS->>DB: Find existing user/file record
    alt Same hash and status COMPLETED
      DIS-->>DC: Return existing document UUID (skip)
    else New, changed, or previously failed file
      DIS->>Status: startAttempt(...)
      DIS->>Status: markProcessing(...)
      DIS->>PDF: Read PDF and split into chunks
      DIS->>DIS: Add file, document, chunk, and user metadata
      opt Existing document
        DIS->>VS: Delete prior chunks for user + document
      end
      DIS->>Embed: Generate embeddings
      Embed-->>VS: Embedding vectors
      DIS->>VS: Add chunks
      DIS->>Status: markCompleted(...)
      DIS->>Status: completeAttempt(...)
      DIS-->>DC: Return document UUID
    end
    DC-->>Client: Upload result
```

## 5. Question-answering flow

```mermaid
sequenceDiagram
    participant Client
    participant CC as ChatController
    participant CS as ChatService
    participant DB as PostgreSQL
    participant RA as RAG Advisor
    participant VS as PGVector
    participant Gemini as Gemini Chat Model

    Client->>CC: GET /api/chat?question=... (+ optional IDs)
    CC->>CC: Resolve authenticated user UUID
    CC->>CS: ask(question, documentId, conversationId, userId)
    CS->>DB: Create/update conversation with owner check
    CS->>RA: Build retrieval request with user filter
    alt documentId supplied
      RA->>VS: Search by user_id AND document_id
    else no documentId
      RA->>VS: Search by user_id
    end
    VS-->>RA: Relevant document chunks
    RA-->>CS: Retrieved context
    CS->>DB: Load/save conversation memory
    CS->>Gemini: Generate grounded answer
    Gemini-->>CS: Proposed answer
    CS->>Gemini: Evaluate whether retrieved evidence supports answer
    Gemini-->>CS: Evidence label
    CS-->>CC: Answer + citations + status + conversationId
    CC-->>Client: JSON response
```

## 6. Data ownership and isolation

- The authenticated user's UUID is resolved from the security context, rather than accepted from a request parameter.
- Document metadata records an owning `user_id`.
- Vector chunks include `user_id` metadata. RAG retrieval always filters by the authenticated user's UUID; when a document UUID is supplied, the filter includes that UUID too.
- Conversation rows store `user_id`. Conversation operations check ownership before reading or changing conversation data.
- Ingestion history is exposed only after checking that the document belongs to the authenticated user.

## 7. Persistence responsibilities

| Data | Storage |
|---|---|
| User accounts | PostgreSQL `users` table (JPA) |
| Document registry and current ingestion status | PostgreSQL `document_ingestion` table |
| Ingestion attempts | PostgreSQL `document_ingestion_history` table |
| Document chunks and embeddings | PGVector `vector_store` table |
| Conversation ownership, title, archive state | PostgreSQL `conversations` table |
| Chat messages | Spring AI JDBC chat-memory tables |

## 8. Important implementation notes

- The repository contains a `VectorStoreConfig` class, but its custom bean is commented out. The active `VectorStore` is expected to be provided by Spring AI auto-configuration through the PGVector starter.
- The application uses JWT access tokens only; refresh-token rotation is not implemented.
- Automated service and integration tests are a future enhancement; the project has so far been validated manually through API testing.
- Confirm transaction participation of the PGVector implementation before relying on a single atomic transaction across document status and vector operations.
