CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(255) NOT NULL CHECK (btrim(name) <> '')
);

CREATE TABLE samples (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    material VARCHAR(255) NOT NULL CHECK (btrim(material) <> ''),
    customer_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR(255) NOT NULL CHECK (status IN ('RECEIVED', 'IN_PROGRESS', 'ACCEPTED', 'REJECTED')),
    received_date DATE NOT NULL
);

CREATE TABLE analysis_methods (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(255) NOT NULL CHECK (btrim(name) <> ''),
    allowed_material VARCHAR(255) NOT NULL CHECK (btrim(allowed_material) <> ''),
    min_value DOUBLE PRECISION NOT NULL,
    max_value DOUBLE PRECISION NOT NULL,
    max_spread DOUBLE PRECISION NOT NULL,
    CHECK (min_value > '-Infinity' AND max_value < 'Infinity' AND min_value <= max_value),
    CHECK (max_spread >= 0 AND max_spread < 'Infinity')
);

CREATE TABLE analyses (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sample_id BIGINT NOT NULL REFERENCES samples(id) ON DELETE CASCADE,
    method_id BIGINT NOT NULL REFERENCES analysis_methods(id),
    status VARCHAR(255) NOT NULL CHECK (status IN ('DRAFT', 'IN_PROGRESS', 'PASSED', 'FAILED', 'CANCELLED')),
    average_value DOUBLE PRECISION,
    CHECK (status NOT IN ('PASSED', 'FAILED') OR average_value IS NOT NULL)
);

CREATE TABLE measurements (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    analysis_id BIGINT NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    value DOUBLE PRECISION NOT NULL CHECK (value > '-Infinity' AND value < 'Infinity'),
    confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    measured_at TIMESTAMP NOT NULL
);

CREATE INDEX ON samples(customer_id);
CREATE INDEX ON analyses(sample_id);
CREATE INDEX ON analyses(method_id);
CREATE INDEX ON measurements(analysis_id);
