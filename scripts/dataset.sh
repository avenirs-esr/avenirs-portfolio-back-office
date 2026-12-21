#!/usr/bin/env bash
# Demo data of the service: src/main/resources/dataset (Docker required).
#
#   ./scripts/dataset.sh check     fails when the data does not follow the changelogs (done by the CI)
#   ./scripts/dataset.sh refresh   plays the new changelogs on the data: run it after adding one
#   ./scripts/dataset.sh export    replaces the data with the content of the local database
#
# export reads the database of the local srv-dev. Its password must be in DATASET_PASSWORD;
# DATASET_URL and DATASET_USER select another database. Never export real data.
# Other arguments go to Maven, for instance -Davenirs-common.version=<branch>-SNAPSHOT.
set -euo pipefail
cd "$(dirname "$0")/.."

action=${1:-check}
[ $# -eq 0 ] || shift
case "$action" in check | refresh | export) ;; *) sed -n '2,11p' "$0"; exit 2 ;; esac

property() { sed -n "s/^spring\.datasource\.$1=//p" src/main/resources/application.properties; }
arguments=("-Ddataset=$action")
if [ "$action" = export ]; then
  : "${DATASET_PASSWORD:?password of the database to export}"
  arguments+=("-Ddataset.url=${DATASET_URL:-$(property url)}")
  arguments+=("-Ddataset.user=${DATASET_USER:-$(property username)}")
fi

./mvnw -q test-compile failsafe:integration-test failsafe:verify -Dit.test=DatasetIT "${arguments[@]}" "$@"
[ "$action" = check ] || git status --short src/main/resources/dataset
