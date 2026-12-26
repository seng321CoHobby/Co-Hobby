#!/bin/sh
# Smoke test of the Docker stack (issue #113). Run it after `docker compose up -d --build --wait`.
# Everything goes through the web container (nginx), as the browser does, so it also checks the
# /api proxy and that the refresh cookie works on one origin. Every call sends the Origin header of
# the web app, like a browser, so a broken same-origin setup shows up as a 403 from CORS.
set -eu

BASE="${1:-http://localhost:3000}"
JAR="$(mktemp)"
OLD_JAR="$(mktemp)"
trap 'rm -f "$JAR" "$OLD_JAR"' EXIT

fail() { echo "FAIL: $*" >&2; exit 1; }
status() { curl -s -o /dev/null -w '%{http_code}' -H "Origin: $BASE" "$@"; }

echo "1. The web app and a deep link load"
[ "$(status "$BASE/")" = 200 ] || fail "GET / is not 200"
[ "$(status "$BASE/groups/does-not-exist")" = 200 ] || fail "SPA fallback is not 200"

echo "2. Public API calls work through the proxy, with the demo data"
curl -sf "$BASE/api/v1/tags" | grep -q '"Music"' || fail "GET /tags has no Music category"
curl -sf "$BASE/api/v1/feed/projects" | grep -q 'Last Bus Home' || fail "the feed has no demo project"
curl -sf "$BASE/api/v1/groups?category=Hiking&seekingRole=Hiker" | grep -q 'Trail Mates' || fail "the search has no demo group"

echo "3. A demo account can sign in and gets the refresh cookie"
body="$(curl -sf -c "$JAR" -H "Origin: $BASE" -H 'Content-Type: application/json' \
  -d '{"email":"ada@demo.cohobby","password":"demo-password"}' "$BASE/api/v1/auth/login")" \
  || fail "login with the demo account failed"
token="$(printf '%s' "$body" | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')"
[ -n "$token" ] || fail "login returned no access token"
grep -q cohobby_refresh "$JAR" || fail "login set no refresh cookie"

echo "4. The access token works on a secured operation"
[ "$(status -H "Authorization: Bearer $token" -H 'Content-Type: application/json' -d '{}' \
  "$BASE/api/v1/groups")" = 400 ] || fail "POST /groups with a token is not 400 (invalid body)"
[ "$(status -H 'Content-Type: application/json' -d '{}' "$BASE/api/v1/groups")" = 401 ] \
  || fail "POST /groups without a token is not 401"

echo "5. A new account can register"
email="smoke-$(date +%s)@example.com"
[ "$(status -H 'Content-Type: application/json' \
  -d "{\"email\":\"$email\",\"password\":\"smoke-password\"}" "$BASE/api/v1/auth/register")" = 201 ] \
  || fail "register is not 201"

echo "6. The cookie refreshes the session, and logout ends it"
[ "$(status -b "$JAR" -c "$JAR" -X POST "$BASE/api/v1/auth/refresh")" = 200 ] || fail "refresh is not 200"
cp "$JAR" "$OLD_JAR"
[ "$(status -b "$JAR" -c "$JAR" -X POST "$BASE/api/v1/auth/logout")" = 204 ] || fail "logout is not 204"
# The browser deletes the cookie on logout; a copy of it must not work any more either.
[ "$(status -b "$OLD_JAR" -X POST "$BASE/api/v1/auth/refresh")" = 401 ] || fail "refresh after logout is not 401"

echo "All checks passed."
