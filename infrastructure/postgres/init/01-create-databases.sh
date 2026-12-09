#!/bin/sh
set -eu

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
  -v catalog_password="$CATALOG_DATABASE_PASSWORD" \
  -v cinema_password="$CINEMA_DATABASE_PASSWORD" \
  -v inventory_password="$INVENTORY_DATABASE_PASSWORD" <<'SQL'
CREATE ROLE catalog_user LOGIN PASSWORD :'catalog_password';
CREATE ROLE cinema_user LOGIN PASSWORD :'cinema_password';
CREATE ROLE inventory_user LOGIN PASSWORD :'inventory_password';
CREATE DATABASE catalog_db OWNER catalog_user;
CREATE DATABASE cinema_db OWNER cinema_user;
CREATE DATABASE inventory_db OWNER inventory_user;
SQL
