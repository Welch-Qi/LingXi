-- Bx: 服务域核心实体 svc_ticket（业务运营中心-服务域）
CREATE TABLE IF NOT EXISTS lingxi_biz.svc_ticket (
    id            BIGINT PRIMARY KEY,
    legacy_id     UUID UNIQUE,
    tenant_id     BIGINT NOT NULL,
    biz_code      VARCHAR(64) NOT NULL,
    title         VARCHAR(512) NOT NULL,
    customer_name VARCHAR(256),
    channel       VARCHAR(32),
    priority      VARCHAR(16) NOT NULL DEFAULT 'MEDIUM',
    status        VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    assignee_id   BIGINT,
    description   TEXT,
    resolved_at   TIMESTAMPTZ,
    created_by    BIGINT,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_by    BIGINT,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted    SMALLINT NOT NULL DEFAULT 0,
    version       INT NOT NULL DEFAULT 0,
    CONSTRAINT uk_svc_ticket_biz UNIQUE (tenant_id, biz_code)
);
