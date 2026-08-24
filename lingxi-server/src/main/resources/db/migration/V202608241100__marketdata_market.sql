-- M12: 全球市场中心核心实体 gm_market（独立于业务运营市场域 lingxi_biz.mkt_* 的数据来源）
CREATE SCHEMA IF NOT EXISTS lingxi_marketdata;

CREATE TABLE IF NOT EXISTS lingxi_marketdata.gm_market (
    id            BIGINT PRIMARY KEY,
    legacy_id     UUID UNIQUE,
    tenant_id     BIGINT NOT NULL,
    biz_code      VARCHAR(64) NOT NULL,
    country_code  VARCHAR(16) NOT NULL,
    name_i18n     JSONB,
    region        VARCHAR(64),
    currency      VARCHAR(16),
    language      VARCHAR(32),
    market_size   VARCHAR(64),
    growth_rate   VARCHAR(32),
    risk_level    VARCHAR(16),
    status        VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    notes         TEXT,
    created_by    BIGINT,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_by    BIGINT,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted    SMALLINT NOT NULL DEFAULT 0,
    version       INT NOT NULL DEFAULT 0,
    CONSTRAINT uk_gm_market_biz UNIQUE (tenant_id, biz_code)
);
