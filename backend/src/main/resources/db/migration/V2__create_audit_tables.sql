-- Create audit table for tracking changes to applications
CREATE TABLE application_audit (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL,
    operation VARCHAR(10) NOT NULL CHECK (operation IN ('INSERT', 'UPDATE', 'DELETE')),
    old_values JSONB,
    new_values JSONB,
    changed_by UUID REFERENCES users(id),
    changed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    trace_id VARCHAR(64)
);

-- Create audit table for tracking changes to decisions
CREATE TABLE decision_audit (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    decision_id UUID NOT NULL,
    application_id UUID NOT NULL,
    operation VARCHAR(10) NOT NULL CHECK (operation IN ('INSERT', 'UPDATE', 'DELETE')),
    old_values JSONB,
    new_values JSONB,
    changed_by UUID REFERENCES users(id),
    changed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    trace_id VARCHAR(64)
);

-- Create indexes for audit tables
CREATE INDEX idx_application_audit_application_id ON application_audit(application_id);
CREATE INDEX idx_application_audit_changed_at ON application_audit(changed_at);
CREATE INDEX idx_application_audit_changed_by ON application_audit(changed_by);
CREATE INDEX idx_application_audit_trace_id ON application_audit(trace_id);

CREATE INDEX idx_decision_audit_decision_id ON decision_audit(decision_id);
CREATE INDEX idx_decision_audit_application_id ON decision_audit(application_id);
CREATE INDEX idx_decision_audit_changed_at ON decision_audit(changed_at);
CREATE INDEX idx_decision_audit_changed_by ON decision_audit(changed_by);
CREATE INDEX idx_decision_audit_trace_id ON decision_audit(trace_id);

-- Create function to update the updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers to automatically update updated_at columns
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_applications_updated_at BEFORE UPDATE ON applications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_documents_updated_at BEFORE UPDATE ON documents
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
