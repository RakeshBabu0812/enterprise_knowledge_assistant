# Enterprise Knowledge Assistant

An AI-powered, multi-user knowledge assistant built with **Java 21, Spring Boot, Spring AI, Google Gemini, PostgreSQL, and PGVector**. Users can upload PDF documents, ask questions grounded in their own documents, and manage persistent conversations.

## Key features

### Authentication and user isolation
- User registration and login using Spring Security and JWT bearer access tokens.
- Password hashing with BCrypt.
- Stateless request authentication.
- User-scoped document and conversation operations.
- User ID metadata is included in vector chunks and applied to RAG retrieval filters so users retrieve only their own documents.

### PDF ingestion and management
- PDF upload with file-size, filename, and PDF-header validation.
- PDF reading and text chunking with Spring AI document utilities.
- Google Gemini embeddings stored in PostgreSQL using PGVector.
- SHA-256 content hashing to detect unchanged files.
- Per-user, per-filename PostgreSQL advisory locking to serialize ingestion attempts.
- Re-ingestion of changed PDFs and retry of failed ingestion attempts.
- Ingestion status and attempt history tracking.
- Document listing with filtering, sorting, and pagination.
- Document details and deletion.

### Retrieval-Augmented Generation (RAG)
- Semantic retrieval from PGVector.
- Retrieval can be scoped to one document or all documents owned by the authenticated user.
- Google Gemini generates answers using retrieved document context.
- Responses include source citations with document ID, filename, page number, and chunk index when available.
- Evidence classification distinguishes `ANSWERED`, `INSUFFICIENT_EVIDENCE`, and `NO_RELEVANT_DOCUMENTS`.

### Conversation management
- Persistent chat memory stored in PostgreSQL.
- Conversation creation and follow-up messages using a conversation UUID.
- Conversation history retrieval.
- Conversation title renaming, archiving, restoring, and deletion.
- Conversation search and pagination.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Backend framework | Spring Boot 4.0.7 |
| AI integration | Spring AI 2.0.0 |
| Chat model | Google Gemini `gemini-3.5-flash-lite` |
| Embedding model | Google `gemini-embedding-001` |
| Vector store | PostgreSQL with PGVector |
| Relational access | Spring JDBC (`JdbcTemplate`) and Spring Data JPA |
| Authentication | Spring Security, JWT, BCrypt |
| PDF processing | Spring AI PDF document reader and text splitter |
| Build | Maven |

## High-level architecture

```mermaid
flowchart TB
    Client[API Client / Postman]
    Security[Spring Security Filter Chain\nJWT Authentication Filter]
    Controllers[REST Controllers]
    CurrentUser[CurrentUserService]
    Auth[AuthService / JwtService]
    Docs[DocumentIngestionService]
    Status[DocumentIngestionStatusService]
    Chat[ChatService]
    Rag[RAG Advisor / Vector Retrieval]
    Memory[Spring AI Chat Memory]
    Gemini[Google Gemini Chat + Embedding Models]
    DB[(PostgreSQL)]
    Vector[(PGVector\nvector_store)]

    Client --> Security --> Controllers
    Controllers --> CurrentUser
    Controllers --> Auth
    Controllers --> Docs
    Controllers --> Status
    Controllers --> Chat
    CurrentUser --> DB
    Auth --> DB
    Docs --> Status
    Docs --> Gemini
    Docs --> Vector
    Docs --> DB
    Status --> DB
    Chat --> Rag
    Chat --> Memory
    Chat --> Gemini
    Rag --> Vector
    Memory --> DB
    Chat --> DB
```

See [ARCHITECTURE.md](ARCHITECTURE.md) for the component responsibilities and request flows.

## Project structure

```text
src/main/java/com/telusko/rag/EnterpriseKnowledgeAssistant/
├── config/        # Spring Security, password, RAG and chat-memory configuration
├── Controller/    # Authentication, chat, conversation and document REST APIs
├── dto/           # Request and response records/classes
├── entity/        # JPA entities
├── exception/     # API error response and global exception handler
├── repository/    # Spring Data repositories
├── security/      # JWT authentication filter
└── service/       # Authentication, JWT, chat and document services

src/main/resources/
├── application-example.properties
└── docs/employee-policy.pdf
```

## Requirements

- JDK 21
- Maven (or the included Maven Wrapper)
- PostgreSQL with the PGVector extension installed
- Google AI / Gemini API credentials with access to the configured chat and embedding models

## Local setup

1. Clone the repository and open the project in your IDE.
2. Create a PostgreSQL database, for example `ragdb`.
3. Enable the PGVector extension in that database:

   ```sql
   CREATE EXTENSION IF NOT EXISTS vector;
   ```

4. Create `src/main/resources/application.properties` from `application-example.properties` and fill in your local values. Do not commit this file.
5. Configure the following properties in `application.properties`:

   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/ragdb
   spring.datasource.username=${DB_USERNAME}
   spring.datasource.password=${DB_PASSWORD}

   spring.ai.google.genai.api-key=${GEMINI_API_KEY}
   spring.ai.google.genai.project-id=${GEMINI_PROJECT_ID}
   spring.ai.google.genai.chat.model=gemini-3.5-flash-lite

   spring.ai.google.genai.embedding.api-key=${GEMINI_API_KEY}
   spring.ai.google.genai.embedding.project-id=${GEMINI_PROJECT_ID}
   spring.ai.google.genai.embedding.text.model=gemini-embedding-001
   spring.ai.google.genai.embedding.text.dimensions=768
   spring.ai.vectorstore.pgvector.dimensions=768
   spring.ai.vectorstore.pgvector.initialize-schema=true
   spring.ai.chat.memory.repository.jdbc.initialize-schema=always
   spring.jpa.hibernate.ddl-auto=update

   app.jwt.secret=${JWT_SECRET}
   app.jwt.expiration=86400000
   ```

   `JWT_SECRET` must be a Base64-encoded key with sufficient length for the configured HMAC signing algorithm. `app.jwt.expiration` is in milliseconds; the example above is 24 hours. Keep database credentials, Gemini credentials, and the JWT secret outside source control.

6. Run the application:

   ```bash
   # Windows
   mvnw.cmd spring-boot:run

   # macOS / Linux
   ./mvnw spring-boot:run
   ```

7. The API is available at `http://localhost:8080` by default.

> Database schema initialization and update settings are configured in the example properties. Review these settings before using the application in production; automatic schema updates are convenient for local development but should be replaced with controlled migrations for production.

## Database tables

Spring creates `users`, the chat memory table and `vector_store` at startup (using the settings in `application-example.properties`). Create the other three tables once, before using the app. Run this in the `ragdb` database (psql or pgAdmin):

```sql
CREATE TABLE IF NOT EXISTS conversations(
  conversation_id UUID PRIMARY KEY, title VARCHAR(255), user_id UUID NOT NULL,
  archived BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE IF NOT EXISTS document_ingestion(
  document_id UUID PRIMARY KEY, file_name VARCHAR(255) NOT NULL, file_hash VARCHAR(64) NOT NULL,
  status VARCHAR(20) NOT NULL, error_message TEXT,
  ingested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, user_id UUID NOT NULL, UNIQUE(user_id,file_name));
CREATE TABLE IF NOT EXISTS document_ingestion_history(
  attempt_id UUID PRIMARY KEY, document_id UUID NOT NULL, file_name VARCHAR(255), file_hash VARCHAR(64),
  status VARCHAR(20), error_message TEXT, started_at TIMESTAMP, completed_at TIMESTAMP);
```

## API overview

All endpoints require a valid `Authorization: Bearer <access-token>` header except registration and login.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Authenticate and receive an access token |

### Documents

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/documents/upload` | Upload and ingest a PDF (`multipart/form-data`, field `file`) |
| GET | `/api/documents` | List documents; supports `fileName`, `status`, `sortBy`, `direction`, `page`, and `size` |
| GET | `/api/documents/{fileName}` | Get document details by filename |
| DELETE | `/api/documents/{documentId}` | Delete a document by UUID |
| GET | `/api/documents/{documentId}/status` | Get current ingestion status |
| GET | `/api/documents/{documentId}/history` | Get paginated ingestion attempt history (`page`, `size`) |

Supported document sort fields are `fileName`, `status`, and `ingestedAt`; sort direction is `ASC` or `DESC`. Pagination defaults to page `0` and size `10`.

### Chat and conversations

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/chat?question=...` | Ask a question and create a conversation if no ID is supplied |
| GET | `/api/chat?question=...&conversationId=...` | Continue an existing conversation |
| GET | `/api/chat?question=...&documentId=...` | Restrict retrieval to a selected document |
| GET | `/api/conversations` | List conversations; supports `page`, `size`, `search`, and `archived` |
| GET | `/api/conversations/{conversationId}/messages` | Retrieve conversation messages |
| PATCH | `/api/conversations/{conversationId}/title` | Rename a conversation |
| PATCH | `/api/conversations/{conversationId}/archive` | Archive a conversation |
| PATCH | `/api/conversations/{conversationId}/restore` | Restore an archived conversation |
| DELETE | `/api/conversations/{conversationId}` | Delete a conversation and its stored chat memory |

The chat response contains a `conversationId`, answer text, source citations, and an evidence status (`ANSWERED`, `INSUFFICIENT_EVIDENCE`, or `NO_RELEVANT_DOCUMENTS`).

## Example request flow

1. Register with `POST /api/auth/register`.
2. Log in with `POST /api/auth/login` and copy the returned access token.
3. Upload a PDF to `POST /api/documents/upload` with the bearer token.
4. Ask a question using `GET /api/chat?question=...`.
5. Save the returned `conversationId` and pass it on subsequent questions to continue the conversation.
6. Use the document and conversation endpoints to inspect ingestion status, sources, history, and saved conversations.

## Security notes

- Never commit `application.properties`, API keys, database passwords, or JWT signing secrets.
- Use HTTPS and appropriately managed secrets when deploying.
- Review CORS, rate limiting, token lifetime, database backups, and schema migrations before production deployment.
- The current implementation uses access tokens; refresh-token rotation is not currently part of the project.

## Current scope and possible future enhancements

- Automated unit and integration tests with JUnit and Mockito.
- Refresh-token rotation and login rate limiting.
- Asynchronous document ingestion and retry/backoff policies.
- Hybrid retrieval, reranking, and streaming chat responses.
- Additional document formats and document versioning.
- Docker-based deployment, CI/CD, monitoring, and centralized logging.

## License

Add a license before distributing or reusing this project publicly. Until a license is added, do not assume the repository grants reuse rights.
