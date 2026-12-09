#!/bin/sh
set -eu

role_count=$(psql --username "$POSTGRES_USER" --dbname postgres -tAc "SELECT count(*) FROM pg_roles WHERE rolname = 'inventory_user'")
if [ "$role_count" = 0 ]; then
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
    -v inventory_password="$INVENTORY_DATABASE_PASSWORD" <<'SQL'
CREATE ROLE inventory_user LOGIN PASSWORD :'inventory_password';
CREATE DATABASE inventory_db OWNER inventory_user;
SQL
fi
