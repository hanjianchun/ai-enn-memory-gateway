-- Create pgvector extension for PostgreSQL
-- This enables vector storage and similarity search capabilities
-- Run this once after installing PostgreSQL

CREATE EXTENSION IF NOT EXISTS vector;

-- Verify the extension is created
SELECT extname, extversion FROM pg_extension WHERE extname = 'vector';

-- Create document table for metadata
CREATE TABLE IF NOT EXISTS document (
    id BIGSERIAL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(512) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    chunk_count INTEGER DEFAULT 0,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_document_status ON document(status);
CREATE INDEX IF NOT EXISTS idx_document_created_at ON document(created_at DESC);
