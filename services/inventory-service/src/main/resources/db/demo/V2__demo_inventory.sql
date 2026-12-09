-- The show IDs match the fictional Cinema demo data. For local demonstrations only.
INSERT INTO show_seats (show_id, row_label, seat_number, price, status)
SELECT show_id, chr(65 + row_index), seat_number,
       CASE WHEN row_index < 2 THEN 320.00 ELSE 220.00 END,
       'AVAILABLE'
FROM generate_series(1, 4) AS show_id
CROSS JOIN generate_series(0, 5) AS row_index
CROSS JOIN generate_series(1, 8) AS seat_number;
