CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE IF NOT EXISTS chunks (
    chunk_id VARCHAR(255) PRIMARY KEY,
    document_id VARCHAR(255) NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    embedding vector(1536),
    hash VARCHAR(255) NOT NULL,
    position_index INTEGER,
    category VARCHAR(255),
    metadata JSONB,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    full_text_vector tsvector
);

CREATE INDEX IF NOT EXISTS idx_chunk_entity ON chunks(entity_id);
CREATE INDEX IF NOT EXISTS idx_chunk_document ON chunks(document_id);
CREATE INDEX IF NOT EXISTS idx_chunk_hash ON chunks(hash);
CREATE INDEX IF NOT EXISTS idx_chunk_embedding_hnsw ON chunks USING hnsw (embedding vector_cosine_ops) WITH (m = 16, ef_construction = 64);
CREATE INDEX IF NOT EXISTS idx_chunk_fulltext ON chunks USING gin(full_text_vector);
CREATE INDEX IF NOT EXISTS idx_chunk_content_trgm ON chunks USING gin(content gin_trgm_ops);

CREATE OR REPLACE FUNCTION update_full_text_vector() RETURNS TRIGGER AS $$
BEGIN
    NEW.full_text_vector := to_tsvector('english', COALESCE(NEW.content, ''));
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_chunk_full_text_vector
    BEFORE INSERT OR UPDATE ON chunks
    FOR EACH ROW
    EXECUTE FUNCTION update_full_text_vector();

