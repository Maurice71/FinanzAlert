CREATE TABLE watchlist_item (
    id         BIGSERIAL PRIMARY KEY,
    symbol     VARCHAR(20)  NOT NULL UNIQUE,
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    added_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE threshold_rule (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(100)   NOT NULL,
    min_absolute_change NUMERIC(10, 4) NOT NULL CHECK (min_absolute_change >= 0),
    active              BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE TABLE trading_signal (
    id            BIGSERIAL PRIMARY KEY,
    symbol        VARCHAR(20)    NOT NULL,
    type          VARCHAR(10)    NOT NULL CHECK (type IN ('BUY', 'SELL', 'HOLD')),
    confidence    NUMERIC(4, 3)  NOT NULL CHECK (confidence >= 0 AND confidence <= 1),
    reasoning     TEXT           NOT NULL,
    risk_flags    TEXT,
    generated_at  TIMESTAMPTZ    NOT NULL DEFAULT now()
);
CREATE INDEX idx_trading_signal_symbol ON trading_signal (symbol);
CREATE INDEX idx_trading_signal_generated_at ON trading_signal (generated_at);

CREATE TABLE notification_event (
    id                BIGSERIAL PRIMARY KEY,
    trading_signal_id BIGINT      REFERENCES trading_signal (id),
    channel           VARCHAR(20) NOT NULL CHECK (channel IN ('TELEGRAM', 'EMAIL')),
    status            VARCHAR(20) NOT NULL CHECK (status IN ('SENT', 'FAILED', 'SKIPPED')),
    sent_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    error_message     TEXT
);

CREATE TABLE scan_run (
    id                   BIGSERIAL PRIMARY KEY,
    run_date             DATE        NOT NULL UNIQUE,
    status                VARCHAR(20) NOT NULL CHECK (status IN ('RUNNING', 'COMPLETED', 'FAILED')),
    started_at            TIMESTAMPTZ NOT NULL,
    finished_at           TIMESTAMPTZ,
    candidates_scanned    INTEGER     NOT NULL DEFAULT 0,
    signals_generated     INTEGER     NOT NULL DEFAULT 0
);

-- Startwerte fuer die Schwellenwert-Regeln
INSERT INTO threshold_rule (name, min_absolute_change, active)
VALUES ('Standard-Schwelle', 3.0000, TRUE);
