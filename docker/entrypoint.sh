#!/bin/sh
set -eu

PORT="${PORT:-8080}"
export CATALINA_OPTS="${CATALINA_OPTS:-} -Dport=${PORT} -Dfile.encoding=UTF-8 -Djava.security.egd=file:/dev/./urandom -XX:MaxRAMPercentage=75.0"

exec /usr/local/tomcat/bin/catalina.sh run
