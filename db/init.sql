CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE points_of_interest (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    wheelchair_accessible BOOLEAN DEFAULT FALSE,
    geom GEOGRAPHY(Point, 4326) NOT NULL
);

CREATE INDEX idx_poi_geom_gist ON points_of_interest USING GIST (geom);
CREATE INDEX idx_poi_category ON points_of_interest (category);

INSERT INTO points_of_interest (name, category, wheelchair_accessible, geom) VALUES
('Rajiv Chowk Metro Gate 4', 'transit', TRUE, ST_SetSRID(ST_MakePoint(77.2195, 28.6328), 4326)::geography),
('Connaught Place Central Park Ramp', 'park', TRUE, ST_SetSRID(ST_MakePoint(77.2197, 28.6324), 4326)::geography),
('Janpath Subway Crossing', 'crossing', FALSE, ST_SetSRID(ST_MakePoint(77.2188, 28.6295), 4326)::geography),
('AIIMS Trauma & Emergency Block', 'hospital', TRUE, ST_SetSRID(ST_MakePoint(77.2090, 28.5672), 4326)::geography),
('Hauz Khas Metro Interchange', 'transit', TRUE, ST_SetSRID(ST_MakePoint(77.2066, 28.5494), 4326)::geography);
