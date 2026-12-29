#!/usr/bin/env bash
set -euo pipefail
echo "[mysql/init] Importing dump into database '${MYSQL_DATABASE}'..."
mysql -uroot -p"${MYSQL_ROOT_PASSWORD}" "${MYSQL_DATABASE}" < /init/init.sql
echo "[mysql/init] Import finished."
