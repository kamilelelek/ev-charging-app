CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE reservations (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    charger_id   BIGINT      NOT NULL REFERENCES chargers (id),
    client_token UUID        NOT NULL,
    start_time   TIMESTAMPTZ NOT NULL,
    end_time     TIMESTAMPTZ NOT NULL,
    status       VARCHAR(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'CANCELLED')),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    cancelled_at TIMESTAMPTZ,

    CONSTRAINT chk_reservations_duration
        CHECK (end_time - start_time BETWEEN INTERVAL '1 hour' AND INTERVAL '6 hours'),
    CONSTRAINT chk_reservations_full_hours
        CHECK (date_trunc('hour', start_time) = start_time AND date_trunc('hour', end_time) = end_time),
    CONSTRAINT excl_reservations_no_overlap
        EXCLUDE USING gist (charger_id WITH =, tstzrange(start_time, end_time, '[)') WITH &&)
        WHERE (status = 'ACTIVE')
);

CREATE INDEX idx_reservations_charger_start ON reservations (charger_id, start_time);
CREATE INDEX idx_reservations_client_token_start ON reservations (client_token, start_time);
