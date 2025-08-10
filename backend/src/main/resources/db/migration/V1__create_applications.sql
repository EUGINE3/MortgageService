CREATE TABLE IF NOT EXISTS applications (
    id UUID PRIMARY KEY,
    national_id VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE TABLE IF NOT EXISTS documents (
    id UUID PRIMARY KEY,
    application_id UUID REFERENCES applications(id),
    file_name TEXT,
    file_type TEXT,
    file_size BIGINT,
    presigned_url TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);
CREATE TABLE IF NOT EXISTS decisions (
    id UUID PRIMARY KEY,
    application_id UUID REFERENCES applications(id),
    approver VARCHAR(128),
    decision VARCHAR(32),
    comments TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);
