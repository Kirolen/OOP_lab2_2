INSERT INTO flights (
    flight_number,
    departure_airport,
    arrival_airport,
    departure_time,
    arrival_time,
    base_price,
    current_price,
    total_seats,
    available_seats,
    status,
    created_at
) VALUES
('WZ101', 'Kyiv', 'Warsaw', NOW() + INTERVAL '2 days', NOW() + INTERVAL '2 days 2 hours', 900.00, 900.00, 180, 120, 'SCHEDULED', NOW()),
('WZ102', 'Kyiv', 'Berlin', NOW() + INTERVAL '5 days', NOW() + INTERVAL '5 days 2 hours 40 minutes', 1100.00, 1100.00, 180, 95, 'SCHEDULED', NOW()),
('WZ103', 'Lviv', 'Prague', NOW() + INTERVAL '8 days', NOW() + INTERVAL '8 days 2 hours 5 minutes', 850.00, 850.00, 150, 70, 'SCHEDULED', NOW()),
('WZ104', 'Kyiv', 'Rome', NOW() + INTERVAL '11 days', NOW() + INTERVAL '11 days 3 hours 30 minutes', 1500.00, 1500.00, 200, 55, 'SCHEDULED', NOW()),
('WZ105', 'Odesa', 'Vienna', NOW() + INTERVAL '14 days', NOW() + INTERVAL '14 days 1 hour 50 minutes', 950.00, 950.00, 160, 140, 'SCHEDULED', NOW()),
('WZ106', 'Kyiv', 'Paris', NOW() + INTERVAL '3 days', NOW() + INTERVAL '3 days 3 hours 20 minutes', 1700.00, 1700.00, 190, 80, 'SCHEDULED', NOW()),
('WZ107', 'Kharkiv', 'Budapest', NOW() + INTERVAL '6 days', NOW() + INTERVAL '6 days 2 hours 15 minutes', 980.00, 980.00, 170, 60, 'SCHEDULED', NOW()),
('WZ108', 'Dnipro', 'Munich', NOW() + INTERVAL '9 days', NOW() + INTERVAL '9 days 2 hours 45 minutes', 1250.00, 1250.00, 180, 130, 'SCHEDULED', NOW()),
('WZ109', 'Kyiv', 'Barcelona', NOW() + INTERVAL '4 days', NOW() + INTERVAL '4 days 4 hours 10 minutes', 1850.00, 1850.00, 200, 110, 'SCHEDULED', NOW()),
('WZ110', 'Lviv', 'Milan', NOW() + INTERVAL '12 days', NOW() + INTERVAL '12 days 2 hours 35 minutes', 1320.00, 1320.00, 175, 90, 'SCHEDULED', NOW());