-- Local demonstration schedule. Recreate the demo database to refresh these dates.
INSERT INTO shows (movie_id, cinema_name, screen_name, starts_at)
SELECT movie_id, cinema_name, screen_name, now() + day_offset * interval '1 day' + hour_offset * interval '1 hour'
FROM (VALUES
  (1, 'CineBook Central', 'Screen 1', 1, 4),
  (1, 'CineBook Riverside', 'Screen 2', 1, 7),
  (2, 'CineBook Central', 'Screen 2', 2, 5),
  (3, 'CineBook Riverside', 'Screen 1', 2, 8)
) AS seed(movie_id, cinema_name, screen_name, day_offset, hour_offset);
