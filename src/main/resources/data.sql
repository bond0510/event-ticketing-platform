-- Users (password: password123 for all users)
INSERT INTO users (name, email, phone, password, organizer) VALUES ('Alice Organizer', 'alice@example.com', '9876543210', '$2a$12$OCTBBPyDTkEZcBatr.EV.uJdMfXDWP7Qg6GvBMkJvXOjKGfVU3h2q', true);
INSERT INTO users (name, email, phone, password, organizer) VALUES ('Bob Customer', 'bob@example.com', '9876543211', '$2a$12$OCTBBPyDTkEZcBatr.EV.uJdMfXDWP7Qg6GvBMkJvXOjKGfVU3h2q', false);
INSERT INTO users (name, email, phone, password, organizer) VALUES ('Carol Customer', 'carol@example.com', '9876543212', '$2a$12$OCTBBPyDTkEZcBatr.EV.uJdMfXDWP7Qg6GvBMkJvXOjKGfVU3h2q', false);

-- Venues
INSERT INTO venues (name, city, address, total_capacity) VALUES ('Grand Arena', 'Mumbai', '123 Main St, Mumbai', 500);
INSERT INTO venues (name, city, address, total_capacity) VALUES ('City Hall', 'Delhi', '456 Central Ave, Delhi', 300);
INSERT INTO venues (name, city, address, total_capacity) VALUES ('Tech Park Auditorium', 'Bangalore', '789 IT Rd, Bangalore', 200);

-- Events
INSERT INTO events (name, description, category, event_date, venue_id, organizer_id, status)
VALUES ('Rock Concert 2026', 'An amazing rock concert', 'Music', '2026-07-15T19:00:00', 1, 1, 'PUBLISHED');

INSERT INTO events (name, description, category, event_date, venue_id, organizer_id, status)
VALUES ('Tech Conference 2026', 'Annual tech conference', 'Technology', '2026-08-20T09:00:00', 3, 1, 'PUBLISHED');

INSERT INTO events (name, description, category, event_date, venue_id, organizer_id, status)
VALUES ('Comedy Night', 'Stand-up comedy show', 'Entertainment', '2026-06-10T20:00:00', 2, 1, 'PUBLISHED');

-- Seats for Rock Concert (Event 1) - 20 seats
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('A', 1, 'VIP', 5000.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('A', 2, 'VIP', 5000.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('A', 3, 'VIP', 5000.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('A', 4, 'VIP', 5000.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('A', 5, 'VIP', 5000.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('B', 1, 'PREMIUM', 3000.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('B', 2, 'PREMIUM', 3000.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('B', 3, 'PREMIUM', 3000.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('B', 4, 'PREMIUM', 3000.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('B', 5, 'PREMIUM', 3000.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('C', 1, 'STANDARD', 1500.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('C', 2, 'STANDARD', 1500.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('C', 3, 'STANDARD', 1500.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('C', 4, 'STANDARD', 1500.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('C', 5, 'STANDARD', 1500.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('D', 1, 'ECONOMY', 800.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('D', 2, 'ECONOMY', 800.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('D', 3, 'ECONOMY', 800.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('D', 4, 'ECONOMY', 800.00, 'AVAILABLE', 1, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('D', 5, 'ECONOMY', 800.00, 'AVAILABLE', 1, 0);

-- Seats for Tech Conference (Event 2) - 10 seats
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('A', 1, 'VIP', 2000.00, 'AVAILABLE', 2, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('A', 2, 'VIP', 2000.00, 'AVAILABLE', 2, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('B', 1, 'STANDARD', 1000.00, 'AVAILABLE', 2, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('B', 2, 'STANDARD', 1000.00, 'AVAILABLE', 2, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('B', 3, 'STANDARD', 1000.00, 'AVAILABLE', 2, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('C', 1, 'ECONOMY', 500.00, 'AVAILABLE', 2, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('C', 2, 'ECONOMY', 500.00, 'AVAILABLE', 2, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('C', 3, 'ECONOMY', 500.00, 'AVAILABLE', 2, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('C', 4, 'ECONOMY', 500.00, 'AVAILABLE', 2, 0);
INSERT INTO seats (seat_row, seat_number, category, price, status, event_id, version) VALUES ('C', 5, 'ECONOMY', 500.00, 'AVAILABLE', 2, 0);

-- Offers
INSERT INTO offers (code, description, discount_percent, valid_from, valid_until, active, event_id)
VALUES ('EARLY20', 'Early bird 20% discount', 20.00, '2026-01-01T00:00:00', '2026-06-30T23:59:59', true, 1);

INSERT INTO offers (code, description, discount_percent, valid_from, valid_until, active, event_id)
VALUES ('FLASH10', 'Flash sale 10% off', 10.00, '2026-05-01T00:00:00', '2026-05-31T23:59:59', true, 1);

INSERT INTO offers (code, description, discount_percent, valid_from, valid_until, active, event_id)
VALUES ('TECH15', 'Tech conference 15% discount', 15.00, '2026-01-01T00:00:00', '2026-08-01T23:59:59', true, 2);
