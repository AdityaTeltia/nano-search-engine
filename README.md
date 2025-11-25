# Nano Search Engine

A distributed multi-tenant search engine with HNSW indexing for intelligent, millisecond-fast queries across dynamic document corpora. Built for agent-oriented retrieval systems.

**Implements:** [Multi-Tenant Search Engine Architecture](https://x.com/abh1a0/status/1993033150323392720)

## Features

- **Hybrid Search**: Combines HNSW vector similarity, full-text search (TSVector), and fuzzy matching
- **Multi-Tenant**: Entity-based partitioning with dynamic search space expansion
- **HNSW Indexing**: Efficient approximate nearest neighbor search via pgvector
- **Intelligent Caching**: Direct KV cache + semantic vector cache with automatic invalidation
- **Distributed Architecture**: Queue-based processing with stateless workers
- **Dual APIs**: REST and gRPC interfaces
- **Real-time Updates**: Handles constantly changing documents with hash-based change detection

## Architecture

### Processing Pipeline
- Document storage → Recursive chunking → Embedding generation → Summarization → Database upsert
- Hash-based categorization to detect and re-embed only changed chunks
- Batch processing with durable workflows

### Search Pipeline
- Query parsing → SQL metadata filtering → Hybrid search (HNSW + full-text + fuzzy) → Score normalization → Optional reranking
- Tunable alpha parameter (0-1) for vector vs text search weighting
- Entity-based search space filtering before vector computation

### Caching Layer
- Direct cache: Query hash → results (Redis KV)
- Semantic cache: Vector similarity fallback for similar queries
- Reverse mapping: Chunk → query hashes for automatic invalidation

## Tech Stack

- **Language**: Java 17
- **Framework**: Spring Boot 3.2
- **Database**: PostgreSQL 15 with pgvector extension
- **Vector Search**: HNSW indexes via pgvector
- **Caching**: Redis
- **Message Queue**: RabbitMQ
- **APIs**: REST (Spring Web) + gRPC

## Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 15 with pgvector extension
- Redis
- RabbitMQ (optional, for workers)

## Quick Setup

### 1. Install Dependencies

```bash
# PostgreSQL with pgvector
brew install postgresql@15
brew services start postgresql@15
createdb searchdb

# Install pgvector extension
cd /tmp && git clone --branch v0.5.1 https://github.com/pgvector/pgvector.git
cd pgvector && make && PG_CONFIG=/opt/homebrew/opt/postgresql@15/bin/pg_config make install

# Create extensions
psql -d searchdb -c "CREATE EXTENSION vector; CREATE EXTENSION pg_trgm;"

# Redis
brew install redis
brew services start redis

# RabbitMQ (optional)
brew install rabbitmq
brew services start rabbitmq
```

### 2. Build

```bash
mvn clean install
```

### 3. Run

```bash
cd search-engine-api
mvn spring-boot:run
```

Application starts on:
- REST API: `http://localhost:8080`
- gRPC: `localhost:9090`

## Configuration

Edit `search-engine-api/src/main/resources/application.yml` or set environment variables:

```bash
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
export REDIS_HOST=localhost
export REDIS_PORT=6379
export RABBITMQ_HOST=localhost
export RABBITMQ_PORT=5672
```

## API Usage

### REST API

**Search:**
```bash
curl -X POST http://localhost:8080/api/v1/search \
  -H "Content-Type: application/json" \
  -d '{
    "queryText": "your search query",
    "entityIds": ["entity1"],
    "topK": 10,
    "alpha": 0.5
  }'
```

**Upload Document:**
```bash
curl -X POST http://localhost:8080/api/v1/documents/upload \
  -F "file=@document.txt" \
  -F "entityId=entity1" \
  -F "source=upload"
```

### gRPC

Use any gRPC client to connect to `localhost:9090`. See `search-engine-grpc/src/main/proto/search.proto` for service definitions.


## Key Components

- **ChunkingService**: Recursive chunking algorithm for unstructured documents
- **EmbeddingService**: Vector embedding generation
- **HybridSearchService**: HNSW + full-text + fuzzy search with score normalization
- **CacheService**: Multi-tier caching with semantic similarity fallback
- **DocumentProcessingService**: End-to-end document processing workflow

## Notes

- Embedding service currently returns placeholder vectors. Integrate with your embedding API (OpenAI, local model, etc.)
- Object storage service is a stub. Implement S3-compatible storage integration
- Workers are optional and can be disabled by setting `spring.rabbitmq.listener.simple.auto-startup: false`

