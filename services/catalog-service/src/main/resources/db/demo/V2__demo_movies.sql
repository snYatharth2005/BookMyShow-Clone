-- Original fictional data for a local interview demonstration.
INSERT INTO movies (id, slug, title, synopsis, language, duration_minutes, status) VALUES
  (1, 'midnight-express', 'Midnight Express', 'A railway engineer discovers a mystery on the last train home.', 'Hindi', 128, 'PUBLISHED'),
  (2, 'monsoon-notes', 'Monsoon Notes', 'Two musicians meet during one unforgettable rainy season.', 'Hindi', 116, 'PUBLISHED'),
  (3, 'the-long-orbit', 'The Long Orbit', 'A space crew must choose between their mission and an unexpected signal.', 'English', 142, 'PUBLISHED'),
  (4, 'untitled-project', 'Untitled Project', 'A film still being prepared for release.', 'English', 100, 'DRAFT');
SELECT setval(pg_get_serial_sequence('movies', 'id'), (SELECT max(id) FROM movies));
