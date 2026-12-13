#!/bin/sh
# Hosts such as Render and Railway give the database as one URL:
#   postgresql://user:password@host:port/database
# Spring needs a JDBC URL plus a separate user and password, so split it here.
# COHOBBY_DB_URL / COHOBBY_DB_USER / COHOBBY_DB_PASSWORD, when set, win over DATABASE_URL.
set -e
if [ -n "$DATABASE_URL" ] && [ -z "$COHOBBY_DB_URL" ]; then
  rest="${DATABASE_URL#*://}"
  userinfo="${rest%%@*}"
  hostpart="${rest#*@}"
  export COHOBBY_DB_URL="jdbc:postgresql://${hostpart}"
  export COHOBBY_DB_USER="${COHOBBY_DB_USER:-${userinfo%%:*}}"
  export COHOBBY_DB_PASSWORD="${COHOBBY_DB_PASSWORD:-${userinfo#*:}}"
fi
exec java -jar /app/app.jar "$@"
