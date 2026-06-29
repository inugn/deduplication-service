CREATE TABLE IF NOT EXISTS request (
    id UUID PRIMARY KEY,
    payload TEXT NOT NULL,
    payload_hash VARCHAR(64) NOT NULL,
    duplicate_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS request_status (
    id BIGSERIAL PRIMARY KEY,
    request_id UUID NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_request FOREIGN KEY (request_id) REFERENCES request(id)
);