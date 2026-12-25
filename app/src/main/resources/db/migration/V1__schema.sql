CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE contractor (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE district (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name          VARCHAR(80) NOT NULL UNIQUE,
    contractor_id BIGINT      NOT NULL REFERENCES contractor (id)
);

CREATE TABLE crew (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contractor_id BIGINT      NOT NULL REFERENCES contractor (id),
    name          VARCHAR(80) NOT NULL UNIQUE,
    crew_type     VARCHAR(20) NOT NULL CHECK (crew_type IN ('SNOWPLOW', 'FOOT_TEAM'))
);

CREATE TABLE app_user (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('CITIZEN', 'CREW', 'INSPECTOR')),
    crew_id       BIGINT REFERENCES crew (id),
    -- A crew member must belong to a crew, and nobody else may.
    CONSTRAINT crew_member_has_crew CHECK ((role = 'CREW') = (crew_id IS NOT NULL))
);

CREATE TABLE cleaning_object (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    district_id BIGINT       NOT NULL REFERENCES district (id),
    object_type VARCHAR(20)  NOT NULL CHECK (object_type IN ('STREET_SEGMENT', 'BUS_STOP', 'SIDEWALK')),
    name        VARCHAR(160) NOT NULL,
    geom        geometry(Geometry, 4326) NOT NULL
);
CREATE INDEX cleaning_object_district_idx ON cleaning_object (district_id);

CREATE TABLE cleaning_record (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    object_id   BIGINT      NOT NULL REFERENCES cleaning_object (id),
    crew_id     BIGINT      NOT NULL REFERENCES crew (id),
    declared_at TIMESTAMPTZ NOT NULL,
    status      VARCHAR(30) NOT NULL CHECK (status IN
        ('DECLARED', 'VERIFIED', 'SUSPICIOUS', 'VIOLATION_CONFIRMED', 'DISMISSED')),
    -- The same crew cannot declare the same object twice at the same moment.
    CONSTRAINT cleaning_record_unique UNIQUE (object_id, crew_id, declared_at)
);
CREATE INDEX cleaning_record_object_idx ON cleaning_record (object_id, declared_at DESC);
CREATE INDEX cleaning_record_crew_idx ON cleaning_record (crew_id, declared_at);

CREATE TABLE gps_point (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    crew_id     BIGINT           NOT NULL REFERENCES crew (id),
    recorded_at TIMESTAMPTZ      NOT NULL,
    lat         DOUBLE PRECISION NOT NULL CHECK (lat BETWEEN -90 AND 90),
    lon         DOUBLE PRECISION NOT NULL CHECK (lon BETWEEN -180 AND 180),
    -- Derived from lat/lon so Java works with plain numbers and PostGIS can measure metres.
    location    geography(Point, 4326)
                GENERATED ALWAYS AS (ST_SetSRID(ST_MakePoint(lon, lat), 4326)::geography) STORED,
    speed_kmh   NUMERIC(5, 1)    NOT NULL CHECK (speed_kmh >= 0),
    -- One position per crew per moment; also makes a resent batch harmless.
    CONSTRAINT gps_point_unique UNIQUE (crew_id, recorded_at)
);
CREATE INDEX gps_point_location_idx ON gps_point USING GIST (location);

CREATE TABLE citizen_report (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    object_id   BIGINT      NOT NULL REFERENCES cleaning_object (id),
    reporter_id BIGINT      NOT NULL REFERENCES app_user (id),
    report_type VARCHAR(30) NOT NULL CHECK (report_type IN
        ('UNCLEANED', 'ICE', 'BLOCKED_STOP', 'BLOCKED_SIDEWALK')),
    description VARCHAR(500),
    photo_url   VARCHAR(500) CHECK (photo_url ~ '^https?://'),
    created_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX citizen_report_object_time_idx ON citizen_report (object_id, created_at);

CREATE TABLE finding (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    record_id   BIGINT       NOT NULL REFERENCES cleaning_record (id) ON DELETE CASCADE,
    rule_code   VARCHAR(50)  NOT NULL,
    explanation VARCHAR(500) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    -- A rule reports a record at most once, even if verification runs again.
    CONSTRAINT finding_unique UNIQUE (record_id, rule_code)
);

CREATE TABLE inspection_decision (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    record_id    BIGINT      NOT NULL UNIQUE REFERENCES cleaning_record (id),
    inspector_id BIGINT      NOT NULL REFERENCES app_user (id),
    decision     VARCHAR(30) NOT NULL CHECK (decision IN ('VIOLATION_CONFIRMED', 'DISMISSED')),
    note         VARCHAR(500),
    decided_at   TIMESTAMPTZ NOT NULL
);
