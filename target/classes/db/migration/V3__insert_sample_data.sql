-- Insert sample users for testing
INSERT INTO users (id, username, email, national_id, first_name, last_name, phone_number, role, is_active) VALUES
('550e8400-e29b-41d4-a716-446655440000', 'john.doe', 'john.doe@example.com', '1234567890', 'John', 'Doe', '+1234567890', 'APPLICANT', true),
('550e8400-e29b-41d4-a716-446655440001', 'jane.smith', 'jane.smith@example.com', '1234567891', 'Jane', 'Smith', '+1234567891', 'APPLICANT', true),
('550e8400-e29b-41d4-a716-446655440002', 'officer.one', 'officer.one@bank.com', '1234567892', 'Officer', 'One', '+1234567892', 'OFFICER', true),
('550e8400-e29b-41d4-a716-446655440003', 'officer.two', 'officer.two@bank.com', '1234567893', 'Officer', 'Two', '+1234567893', 'OFFICER', true);

-- Insert sample applications for testing
INSERT INTO applications (id, applicant_id, national_id, first_name, last_name, email, phone_number, annual_income, employment_status, loan_amount, loan_purpose, property_address, property_value, status) VALUES
('660e8400-e29b-41d4-a716-446655440000', '550e8400-e29b-41d4-a716-446655440000', '1234567890', 'John', 'Doe', 'john.doe@example.com', '+1234567890', 75000.00, 'EMPLOYED', 250000.00, 'HOME_PURCHASE', '123 Main St, Anytown, ST 12345', 300000.00, 'SUBMITTED'),
('660e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440001', '1234567891', 'Jane', 'Smith', 'jane.smith@example.com', '+1234567891', 85000.00, 'EMPLOYED', 180000.00, 'REFINANCE', '456 Oak Ave, Somewhere, ST 54321', 220000.00, 'UNDER_REVIEW');

-- Insert sample documents for testing
INSERT INTO documents (id, application_id, document_type, file_name, file_type, file_size, presigned_url, upload_status) VALUES
('770e8400-e29b-41d4-a716-446655440000', '660e8400-e29b-41d4-a716-446655440000', 'INCOME_STATEMENT', 'income_statement.pdf', 'application/pdf', 1024000, 'https://s3.example.com/documents/income_statement.pdf', 'UPLOADED'),
('770e8400-e29b-41d4-a716-446655440001', '660e8400-e29b-41d4-a716-446655440000', 'BANK_STATEMENT', 'bank_statement.pdf', 'application/pdf', 2048000, 'https://s3.example.com/documents/bank_statement.pdf', 'UPLOADED'),
('770e8400-e29b-41d4-a716-446655440002', '660e8400-e29b-41d4-a716-446655440001', 'INCOME_STATEMENT', 'jane_income.pdf', 'application/pdf', 1536000, 'https://s3.example.com/documents/jane_income.pdf', 'UPLOADED');

-- Insert sample decision for testing
INSERT INTO decisions (id, application_id, officer_id, decision, comments) VALUES
('880e8400-e29b-41d4-a716-446655440000', '660e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440002', 'APPROVED', 'Application meets all criteria. Good credit score and stable income.');
