-- Migration V4: Add Spring Batch metadata tables
-- Required for batch job execution tracking (ExpiredOffersProcessor)

-- ============================================================================
-- Spring Batch Job Instance
-- ============================================================================
CREATE TABLE IF NOT EXISTS batch_job_instance (
    job_instance_id BIGSERIAL PRIMARY KEY,
    version BIGINT,
    job_name VARCHAR(100) NOT NULL,
    job_key VARCHAR(32) NOT NULL,
    CONSTRAINT job_inst_un UNIQUE (job_name, job_key)
);

-- ============================================================================
-- Spring Batch Job Execution
-- ============================================================================
CREATE TABLE IF NOT EXISTS batch_job_execution (
    job_execution_id BIGSERIAL PRIMARY KEY,
    version BIGINT,
    job_instance_id BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    status VARCHAR(10),
    exit_code VARCHAR(2500),
    exit_message VARCHAR(2500),
    last_updated TIMESTAMP,
    CONSTRAINT job_inst_exec_fk FOREIGN KEY (job_instance_id)
        REFERENCES batch_job_instance(job_instance_id)
);

-- ============================================================================
-- Spring Batch Job Execution Parameters
-- ============================================================================
CREATE TABLE IF NOT EXISTS batch_job_execution_params (
    job_execution_id BIGINT NOT NULL,
    parameter_name VARCHAR(100) NOT NULL,
    parameter_type VARCHAR(100) NOT NULL,
    parameter_value VARCHAR(2500),
    identifying CHAR(1) NOT NULL,
    CONSTRAINT job_exec_params_fk FOREIGN KEY (job_execution_id)
        REFERENCES batch_job_execution(job_execution_id)
);

-- ============================================================================
-- Spring Batch Step Execution
-- ============================================================================
CREATE TABLE IF NOT EXISTS batch_step_execution (
    step_execution_id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL,
    step_name VARCHAR(100) NOT NULL,
    job_execution_id BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    status VARCHAR(10),
    commit_count BIGINT,
    read_count BIGINT,
    filter_count BIGINT,
    write_count BIGINT,
    read_skip_count BIGINT,
    write_skip_count BIGINT,
    process_skip_count BIGINT,
    rollback_count BIGINT,
    exit_code VARCHAR(2500),
    exit_message VARCHAR(2500),
    last_updated TIMESTAMP,
    CONSTRAINT job_exec_step_fk FOREIGN KEY (job_execution_id)
        REFERENCES batch_job_execution(job_execution_id)
);

-- ============================================================================
-- Spring Batch Step Execution Context
-- ============================================================================
CREATE TABLE IF NOT EXISTS batch_step_execution_context (
    step_execution_id BIGINT PRIMARY KEY,
    short_context VARCHAR(2500) NOT NULL,
    serialized_context TEXT,
    CONSTRAINT step_exec_ctx_fk FOREIGN KEY (step_execution_id)
        REFERENCES batch_step_execution(step_execution_id)
);

-- ============================================================================
-- Spring Batch Job Execution Context
-- ============================================================================
CREATE TABLE IF NOT EXISTS batch_job_execution_context (
    job_execution_id BIGINT PRIMARY KEY,
    short_context VARCHAR(2500) NOT NULL,
    serialized_context TEXT,
    CONSTRAINT job_exec_ctx_fk FOREIGN KEY (job_execution_id)
        REFERENCES batch_job_execution(job_execution_id)
);

-- ============================================================================
-- Performance Indexes
-- ============================================================================
CREATE INDEX IF NOT EXISTS idx_job_inst_name ON batch_job_instance(job_name);
CREATE INDEX IF NOT EXISTS idx_job_exec_inst_id ON batch_job_execution(job_instance_id);
CREATE INDEX IF NOT EXISTS idx_step_exec_job_id ON batch_step_execution(job_execution_id);
