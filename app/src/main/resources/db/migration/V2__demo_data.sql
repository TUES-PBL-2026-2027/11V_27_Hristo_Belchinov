-- Demo data for development and the project defence.
-- Contractors are fictional. Coordinates are approximate points inside each district.

INSERT INTO contractor (name) VALUES
    ('Фирма А (демо)'),
    ('Фирма Б (демо)');

INSERT INTO district (name, contractor_id) VALUES
    ('Младост', (SELECT id FROM contractor WHERE name = 'Фирма А (демо)')),
    ('Оборище', (SELECT id FROM contractor WHERE name = 'Фирма А (демо)')),
    ('Люлин',   (SELECT id FROM contractor WHERE name = 'Фирма Б (демо)'));

INSERT INTO crew (contractor_id, name, crew_type) VALUES
    ((SELECT id FROM contractor WHERE name = 'Фирма А (демо)'), 'Снегорин А-1', 'SNOWPLOW'),
    ((SELECT id FROM contractor WHERE name = 'Фирма Б (демо)'), 'Снегорин Б-1', 'SNOWPLOW'),
    ((SELECT id FROM contractor WHERE name = 'Фирма А (демо)'), 'Пешеходен екип А-2', 'FOOT_TEAM');

INSERT INTO cleaning_object (district_id, object_type, name, geom) VALUES
    ((SELECT id FROM district WHERE name = 'Младост'), 'STREET_SEGMENT', 'Младост – уличен участък 1',
        ST_GeomFromText('LINESTRING(23.3700 42.6530, 23.3725 42.6515)', 4326)),
    ((SELECT id FROM district WHERE name = 'Младост'), 'BUS_STOP', 'Младост – спирка 1',
        ST_GeomFromText('POINT(23.3740 42.6505)', 4326)),
    ((SELECT id FROM district WHERE name = 'Младост'), 'SIDEWALK', 'Младост – тротоар 1',
        ST_GeomFromText('LINESTRING(23.3750 42.6500, 23.3768 42.6490)', 4326)),

    ((SELECT id FROM district WHERE name = 'Оборище'), 'STREET_SEGMENT', 'Оборище – уличен участък 1',
        ST_GeomFromText('LINESTRING(23.3400 42.6975, 23.3430 42.6970)', 4326)),
    ((SELECT id FROM district WHERE name = 'Оборище'), 'BUS_STOP', 'Оборище – спирка 1',
        ST_GeomFromText('POINT(23.3445 42.6968)', 4326)),
    ((SELECT id FROM district WHERE name = 'Оборище'), 'SIDEWALK', 'Оборище – тротоар 1',
        ST_GeomFromText('LINESTRING(23.3455 42.6965, 23.3475 42.6961)', 4326)),

    ((SELECT id FROM district WHERE name = 'Люлин'), 'STREET_SEGMENT', 'Люлин – уличен участък 1',
        ST_GeomFromText('LINESTRING(23.2520 42.7150, 23.2550 42.7140)', 4326)),
    ((SELECT id FROM district WHERE name = 'Люлин'), 'BUS_STOP', 'Люлин – спирка 1',
        ST_GeomFromText('POINT(23.2565 42.7135)', 4326)),
    ((SELECT id FROM district WHERE name = 'Люлин'), 'SIDEWALK', 'Люлин – тротоар 1',
        ST_GeomFromText('LINESTRING(23.2575 42.7132, 23.2595 42.7126)', 4326));
