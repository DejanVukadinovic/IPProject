#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TMP_DIR="$ROOT_DIR/tmp/run-all"
TOMCAT_WEBAPPS="$TMP_DIR/tomcat-webapps"
LOG_DIR="$TMP_DIR/logs"
VITE_LOG="$LOG_DIR/student-react.log"
VITE_PID_FILE="$TMP_DIR/student-react.pid"
TOMCAT_CONTAINER="${TOMCAT_CONTAINER:-ip-tomcat}"
TOMCAT_PORT="${TOMCAT_PORT:-8081}"
STUDENT_PORT="${STUDENT_PORT:-5173}"
BACKEND_URL="${BACKEND_URL:-http://localhost:8080}"
JSP_BACKEND_URL="${JSP_BACKEND_URL:-http://host.docker.internal:8080}"

usage() {
  cat <<USAGE
Usage: ./run-all.sh [command]

Commands:
  start     Start the whole project (default)
  stop      Stop React, Tomcat, and Docker Compose services
  restart   Stop everything, then start everything
  status    Show running services and local URLs
  logs      Follow React, Tomcat, and backend logs

Environment overrides:
  TOMCAT_PORT=8081
  STUDENT_PORT=5173
  BACKEND_URL=http://localhost:8080
  JSP_BACKEND_URL=http://host.docker.internal:8080
USAGE
}

need_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing required command: $1" >&2
    exit 1
  fi
}

compose() {
  docker compose "$@"
}

wait_for_backend() {
  echo "Waiting for backend at $BACKEND_URL/api/health ..."
  for _ in {1..60}; do
    if curl --fail --silent "$BACKEND_URL/api/health" >/dev/null; then
      echo "Backend is healthy."
      return 0
    fi
    sleep 2
  done

  echo "Backend did not become healthy within 120 seconds." >&2
  return 1
}

wait_for_http() {
  local name="$1"
  local url="$2"

  echo "Waiting for $name at $url ..."
  for _ in {1..45}; do
    if curl --fail --silent "$url" >/dev/null; then
      echo "$name is reachable."
      return 0
    fi
    sleep 2
  done

  echo "$name did not become reachable at $url." >&2
  return 1
}

patch_war_api_base() {
  local app="$1"
  local war_file="$2"
  local work_dir="$TMP_DIR/${app}-war"

  rm -rf "$work_dir"
  mkdir -p "$work_dir"

  (
    cd "$work_dir"
    jar xf "$war_file"
    sed -i.bak "s#http://localhost:8080#$JSP_BACKEND_URL#g" WEB-INF/web.xml
    rm -f WEB-INF/web.xml.bak
    jar cf "$TOMCAT_WEBAPPS/${app}.war" .
  )
}

build_jsp_portals() {
  echo "Building JSP portals ..."
  "$ROOT_DIR/backend/mvnw" -q -f "$ROOT_DIR/company-jsp/pom.xml" package
  "$ROOT_DIR/backend/mvnw" -q -f "$ROOT_DIR/faculty-jsp/pom.xml" package

  rm -rf "$TOMCAT_WEBAPPS"
  mkdir -p "$TOMCAT_WEBAPPS"

  patch_war_api_base "company-jsp" "$ROOT_DIR/company-jsp/target/company-jsp.war"
  patch_war_api_base "faculty-jsp" "$ROOT_DIR/faculty-jsp/target/faculty-jsp.war"
}

start_tomcat() {
  echo "Starting Tomcat on port $TOMCAT_PORT ..."
  docker rm -f "$TOMCAT_CONTAINER" >/dev/null 2>&1 || true
  docker run -d \
    --name "$TOMCAT_CONTAINER" \
    --add-host host.docker.internal:host-gateway \
    -p "$TOMCAT_PORT:8080" \
    -v "$TOMCAT_WEBAPPS:/usr/local/tomcat/webapps:ro" \
    tomcat:10.1-jdk17 >/dev/null
}

start_react() {
  if [ ! -d "$ROOT_DIR/student-react/node_modules" ]; then
    echo "Installing React dependencies ..."
    npm --prefix "$ROOT_DIR/student-react" install
  fi

  if [ -f "$VITE_PID_FILE" ] && kill -0 "$(cat "$VITE_PID_FILE")" >/dev/null 2>&1; then
    echo "React dev server is already running."
    return 0
  fi

  echo "Starting React dev server on port $STUDENT_PORT ..."
  mkdir -p "$LOG_DIR"
  (
    cd "$ROOT_DIR/student-react"
    npm run dev -- --host 0.0.0.0 --port "$STUDENT_PORT"
  ) >"$VITE_LOG" 2>&1 &
  echo $! > "$VITE_PID_FILE"
}

start_all() {
  need_command docker
  need_command curl
  need_command jar
  need_command npm

  mkdir -p "$TMP_DIR" "$LOG_DIR"

  if ! grep -q '^SPRING_PROFILES_ACTIVE=' "$ROOT_DIR/.env" 2>/dev/null; then
    printf '\nSPRING_PROFILES_ACTIVE=docker,dev\n' >> "$ROOT_DIR/.env"
  fi

  echo "Starting Docker Compose services ..."
  (cd "$ROOT_DIR" && compose up -d --build)
  wait_for_backend

  build_jsp_portals
  start_tomcat
  start_react

  wait_for_http "Tomcat" "http://localhost:$TOMCAT_PORT/company-jsp/login"
  wait_for_http "React" "http://localhost:$STUDENT_PORT"

  status
}

stop_react() {
  if [ -f "$VITE_PID_FILE" ]; then
    local pid
    pid="$(cat "$VITE_PID_FILE")"
    if kill -0 "$pid" >/dev/null 2>&1; then
      echo "Stopping React dev server ..."
      kill "$pid" >/dev/null 2>&1 || true
    fi
    rm -f "$VITE_PID_FILE"
  fi
}

stop_all() {
  stop_react
  echo "Stopping Tomcat ..."
  docker rm -f "$TOMCAT_CONTAINER" >/dev/null 2>&1 || true
  echo "Stopping Docker Compose services ..."
  (cd "$ROOT_DIR" && compose down)
}

status() {
  echo
  echo "Project URLs:"
  echo "  Backend API:     $BACKEND_URL"
  echo "  Student React:   http://localhost:$STUDENT_PORT"
  echo "  Company JSP:     http://localhost:$TOMCAT_PORT/company-jsp/login"
  echo "  Faculty JSP:     http://localhost:$TOMCAT_PORT/faculty-jsp/login"
  echo "  MinIO Console:   http://localhost:9001"
  echo
  echo "Useful commands:"
  echo "  ./run-all.sh logs"
  echo "  ./run-all.sh stop"
}

show_logs() {
  need_command docker
  mkdir -p "$LOG_DIR"
  touch "$VITE_LOG"
  tail -f "$VITE_LOG" <(docker logs -f "$TOMCAT_CONTAINER" 2>&1) <(cd "$ROOT_DIR" && compose logs -f backend)
}

case "${1:-start}" in
  start)
    start_all
    ;;
  stop)
    stop_all
    ;;
  restart)
    stop_all
    start_all
    ;;
  status)
    status
    ;;
  logs)
    show_logs
    ;;
  help|-h|--help)
    usage
    ;;
  *)
    usage
    exit 1
    ;;
esac
