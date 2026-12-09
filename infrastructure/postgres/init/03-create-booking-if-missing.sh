#!/bin/sh
set -eu

role_count=$(psql --username "$POSTGRES_USER" --dbname postgres -tAc "SELECT count(*) FROM pg_roles WHERE rolname = 'booking_user'")
if [ "$role_count" = 0 ]; then
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
    -v booking_password="$BOOKING_DATABASE_PASSWORD" <<'SQL'
CREATE ROLE booking_user LOGIN PASSWORD :'booking_password';
CREATE DATABASE booking_db OWNER booking_user;
SQL
fi
