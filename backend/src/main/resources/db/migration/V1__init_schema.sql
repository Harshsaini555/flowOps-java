-- V1__init_schema.sql  (MySQL 8.0)

CREATE TABLE users (
    id          CHAR(36)     NOT NULL DEFAULT (UUID()),
    tenant_id   CHAR(36)     NOT NULL,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(255) NOT NULL,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(50)  NOT NULL,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_tenant_email (tenant_id, email)
);

CREATE INDEX idx_users_tenant ON users(tenant_id);

CREATE TABLE refresh_tokens (
    id          CHAR(36)     NOT NULL DEFAULT (UUID()),
    token       VARCHAR(255) NOT NULL,
    user_id     CHAR(36)     NOT NULL,
    expires_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_rt_token (token),
    CONSTRAINT fk_rt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_rt_user ON refresh_tokens(user_id);

CREATE TABLE workflows (
    id          CHAR(36)     NOT NULL DEFAULT (UUID()),
    tenant_id   CHAR(36)     NOT NULL,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    created_by  CHAR(36)     NOT NULL,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_wf_created_by FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE INDEX idx_workflows_tenant ON workflows(tenant_id);

CREATE TABLE workflow_instances (
    id            CHAR(36)    NOT NULL DEFAULT (UUID()),
    workflow_id   CHAR(36)    NOT NULL,
    initiated_by  CHAR(36)    NOT NULL,
    current_state VARCHAR(50) NOT NULL,
    status        VARCHAR(50) NOT NULL,
    created_at    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_wi_workflow    FOREIGN KEY (workflow_id)  REFERENCES workflows(id),
    CONSTRAINT fk_wi_initiated   FOREIGN KEY (initiated_by) REFERENCES users(id)
);

CREATE INDEX idx_wi_workflow     ON workflow_instances(workflow_id);
CREATE INDEX idx_wi_initiated_by ON workflow_instances(initiated_by);

CREATE TABLE workflow_actions (
    id                   CHAR(36)    NOT NULL DEFAULT (UUID()),
    workflow_instance_id CHAR(36)    NOT NULL,
    action               VARCHAR(100) NOT NULL,
    from_state           VARCHAR(50),
    to_state             VARCHAR(50),
    performed_by         CHAR(36)    NOT NULL,
    timestamp            DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_wa_instance     FOREIGN KEY (workflow_instance_id) REFERENCES workflow_instances(id),
    CONSTRAINT fk_wa_performed_by FOREIGN KEY (performed_by)         REFERENCES users(id)
);

CREATE INDEX idx_wa_instance ON workflow_actions(workflow_instance_id);

CREATE TABLE audit_logs (
    id          CHAR(36)     NOT NULL DEFAULT (UUID()),
    tenant_id   CHAR(36)     NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id   CHAR(36)     NOT NULL,
    action      VARCHAR(100) NOT NULL,
    actor       VARCHAR(255) NOT NULL,
    timestamp   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id)
);

CREATE INDEX idx_audit_tenant ON audit_logs(tenant_id);
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);

CREATE TABLE notifications (
    id           CHAR(36)     NOT NULL DEFAULT (UUID()),
    tenant_id    CHAR(36)     NOT NULL,
    recipient_id CHAR(36)     NOT NULL,
    title        VARCHAR(255) NOT NULL,
    message      TEXT         NOT NULL,
    read_status  TINYINT(1)   NOT NULL DEFAULT 0,
    created_at   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_notif_recipient FOREIGN KEY (recipient_id) REFERENCES users(id)
);

CREATE INDEX idx_notif_tenant    ON notifications(tenant_id);
CREATE INDEX idx_notif_recipient ON notifications(recipient_id);
