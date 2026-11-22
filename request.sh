#!/bin/sh
# Peticiones de prueba a la API. Uso: sh request.sh [url-de-la-web]
# La app tiene que estar arrancada (PAGESPEED_API_KEY=... ./mvnw spring-boot:run)

BASE=http://localhost:8080
WEB=${1:-https://example.com}

echo "\n--- Alta"
curl -s -w "  [%{http_code}]\n" -X POST "$BASE/websites" \
  -H "Content-Type: application/json" \
  -d "{\"url\":\"$WEB\",\"nombre\":\"Prueba\"}"

echo "\n--- Listar"
curl -s -w "  [%{http_code}]\n" "$BASE/websites"

echo "\n--- Buscar por dominio"
curl -s -w "  [%{http_code}]\n" "$BASE/websites/search?domain=example"

echo "\n--- Auditar (tarda 10-30 s)"
curl -s -w "  [%{http_code}]\n" -X POST "$BASE/audits?url=$WEB"

echo "\n--- Histórico"
curl -s -w "  [%{http_code}]\n" "$BASE/audits?url=$WEB"

echo "\n--- Errores esperados"
curl -s -w "  [%{http_code}] ← duplicada, debe ser 409\n" -X POST "$BASE/websites" \
  -H "Content-Type: application/json" -d "{\"url\":\"$WEB\",\"nombre\":\"Prueba\"}"
curl -s -w "  [%{http_code}] ← URL sin http, debe ser 400\n" -X POST "$BASE/websites" \
  -H "Content-Type: application/json" -d '{"url":"example.com","nombre":"Prueba"}'
curl -s -w "  [%{http_code}] ← no existe, debe ser 404\n" -X POST "$BASE/audits?url=https://noexiste.com"

echo "\n--- Borrar"
curl -s -w "  [%{http_code}]\n" -X DELETE "$BASE/websites?url=$WEB"
