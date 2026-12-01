CREATE TABLE chargers (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name           VARCHAR(100)     NOT NULL UNIQUE,
    city           VARCHAR(50)      NOT NULL,
    region         VARCHAR(20)      NOT NULL CHECK (region IN ('ENGLAND', 'SCOTLAND', 'WALES')),
    latitude       DOUBLE PRECISION NOT NULL CHECK (latitude BETWEEN -90 AND 90),
    longitude      DOUBLE PRECISION NOT NULL CHECK (longitude BETWEEN -180 AND 180),
    connector_type VARCHAR(20)      NOT NULL CHECK (connector_type IN ('TYPE_2', 'CCS', 'CHADEMO')),
    current_type   VARCHAR(2)       NOT NULL CHECK (current_type IN ('AC', 'DC')),
    power_kw       DECIMAL(6, 2)    NOT NULL CHECK (power_kw > 0),
    access_type    VARCHAR(10)      NOT NULL DEFAULT 'PUBLIC' CHECK (access_type IN ('PUBLIC', 'PRIVATE')),
    created_at     TIMESTAMPTZ      NOT NULL DEFAULT NOW()
);
