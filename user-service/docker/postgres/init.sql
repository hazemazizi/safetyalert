-- PostgreSQL initialization script for User Service Audit Logs

-- Create extension for UUID generation
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create audit_logs table
CREATE TABLE IF NOT EXISTS audit_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id VARCHAR(255),
    event_type VARCHAR(100) NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'low',
    description TEXT NOT NULL,
    metadata JSONB,
    old_values JSONB,
    new_values JSONB,
    ip_address INET,
    user_agent TEXT,
    session_id VARCHAR(255),
    device_id VARCHAR(255),
    device_type VARCHAR(100),
    browser VARCHAR(100),
    operating_system VARCHAR(100),
    location VARCHAR(255),
    request_id VARCHAR(255),
    service_name VARCHAR(255),
    correlation_id VARCHAR(255),
    is_system_generated BOOLEAN DEFAULT FALSE,
    is_security_event BOOLEAN DEFAULT FALSE,
    requires_review BOOLEAN DEFAULT FALSE,
    review_notes TEXT,
    reviewed_by VARCHAR(255),
    reviewed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_audit_logs_user_id_created_at ON audit_logs (user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_logs_event_type_created_at ON audit_logs (event_type, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_logs_severity_created_at ON audit_logs (severity, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_logs_ip_address_created_at ON audit_logs (ip_address, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_logs_created_at ON audit_logs (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_logs_user_id ON audit_logs (user_id);
CREATE INDEX IF NOT EXISTS idx_audit_logs_event_type ON audit_logs (event_type);
CREATE INDEX IF NOT EXISTS idx_audit_logs_is_security_event ON audit_logs (is_security_event);
CREATE INDEX IF NOT EXISTS idx_audit_logs_requires_review ON audit_logs (requires_review);

-- Create function for automatic cleanup of old audit logs
CREATE OR REPLACE FUNCTION cleanup_old_audit_logs()
RETURNS void AS $$
BEGIN
    -- Delete audit logs older than 365 days
    DELETE FROM audit_logs 
    WHERE created_at < NOW() - INTERVAL '365 days';
    
    -- Log the cleanup operation
    RAISE NOTICE 'Audit logs older than 365 days have been cleaned up at %', NOW();
END;
$$ LANGUAGE plpgsql;

-- Create a view for high-severity security events
CREATE OR REPLACE VIEW security_events AS
SELECT 
    id,
    user_id,
    event_type,
    description,
    ip_address,
    user_agent,
    device_id,
    created_at,
    requires_review,
    review_notes,
    reviewed_by,
    reviewed_at
FROM audit_logs 
WHERE is_security_event = TRUE 
   OR severity IN ('high', 'critical')
ORDER BY created_at DESC;

-- Create a view for events requiring review
CREATE OR REPLACE VIEW events_requiring_review AS
SELECT 
    id,
    user_id,
    event_type,
    severity,
    description,
    metadata,
    ip_address,
    user_agent,
    created_at
FROM audit_logs 
WHERE requires_review = TRUE 
  AND reviewed_at IS NULL
ORDER BY created_at DESC;

-- Create a function to get user activity summary
CREATE OR REPLACE FUNCTION get_user_activity_summary(user_uuid VARCHAR(255), days_back INTEGER DEFAULT 30)
RETURNS TABLE (
    total_events BIGINT,
    login_events BIGINT,
    security_events BIGINT,
    last_activity TIMESTAMP,
    unique_ips BIGINT
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        COUNT(*) as total_events,
        COUNT(*) FILTER (WHERE event_type LIKE '%login%') as login_events,
        COUNT(*) FILTER (WHERE is_security_event = TRUE) as security_events,
        MAX(created_at) as last_activity,
        COUNT(DISTINCT ip_address) as unique_ips
    FROM audit_logs 
    WHERE user_id = user_uuid
      AND created_at >= NOW() - INTERVAL '1 day' * days_back;
END;
$$ LANGUAGE plpgsql;

-- Grant permissions
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO postgres;

-- Insert a sample audit log entry
INSERT INTO audit_logs (
    user_id,
    event_type,
    severity,
    description,
    metadata,
    ip_address,
    user_agent,
    is_system_generated
) VALUES (
    'system',
    'service_initialized',
    'low',
    'Audit log service initialized',
    '{"version": "1.0.0", "database": "postgresql"}'::jsonb,
    '127.0.0.1',
    'System',
    true
);

-- Display success message
DO $$
BEGIN
    RAISE NOTICE 'User Service audit log database initialized successfully!';
    RAISE NOTICE 'Tables created: audit_logs';
    RAISE NOTICE 'Views created: security_events, events_requiring_review';
    RAISE NOTICE 'Functions created: cleanup_old_audit_logs(), get_user_activity_summary()';
END $$;