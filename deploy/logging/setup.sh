#!/usr/bin/env bash
# Safe to run again: every request replaces the same objects.
set -euo pipefail

send() {
  curl -fsS -H 'kbn-xsrf: true' "$@" && echo
}

send -X PUT http://elasticsearch:9200/_index_template/library-logs \
  -H 'Content-Type: application/json' --data @- <<'JSON'
{
  "index_patterns": ["logs-library-*"],
  "data_stream": {},
  "priority": 300,
  "composed_of": ["ecs@mappings"],
  "template": {
    "settings": { "number_of_replicas": 0 },
    "lifecycle": { "data_retention": "7d" },
    "mappings": {
      "properties": {
        "correlationId": { "type": "keyword" },
        "traceId": { "type": "keyword" },
        "spanId": { "type": "keyword" }
      }
    }
  }
}
JSON

send -X POST http://kibana:5601/api/data_views/data_view \
  -H 'Content-Type: application/json' --data @- <<'JSON'
{
  "override": true,
  "data_view": {
    "id": "library-logs",
    "name": "Library logs",
    "title": "logs-library-*",
    "timeFieldName": "@timestamp"
  }
}
JSON

send -X POST 'http://kibana:5601/api/saved_objects/_import?overwrite=true' \
  --form file=@/setup/kibana-search.ndjson
