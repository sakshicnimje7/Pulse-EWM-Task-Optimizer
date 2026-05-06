#!/bin/sh

set -e

WRAPPER_DIR="$(cd "$(dirname "$0")" && pwd)/.mvn/wrapper"
WRAPPER_JAR="$WRAPPER_DIR/maven-wrapper.jar"
WRAPPER_PROPERTIES="$WRAPPER_DIR/maven-wrapper.properties"

if [ ! -f "$WRAPPER_PROPERTIES" ]; then
  echo "[ERROR] Maven wrapper properties file not found: $WRAPPER_PROPERTIES"
  exit 1
fi

if [ ! -f "$WRAPPER_JAR" ]; then
  echo "[INFO] Maven wrapper JAR not found. Downloading..."
  WRAPPER_URL=$(grep '^wrapperUrl=' "$WRAPPER_PROPERTIES" | sed 's/wrapperUrl=//')
  if [ -z "$WRAPPER_URL" ]; then
    echo "[ERROR] wrapperUrl is missing in maven-wrapper.properties"
    exit 1
  fi
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$WRAPPER_URL" -o "$WRAPPER_JAR"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$WRAPPER_URL" -O "$WRAPPER_JAR"
  else
    echo "[ERROR] Neither curl nor wget is available to download maven-wrapper.jar"
    exit 1
  fi
fi

if [ -n "$JAVA_HOME" ]; then
  RUN_JAVA="$JAVA_HOME/bin/java"
else
  RUN_JAVA="java"
fi

exec "$RUN_JAVA" -classpath "$WRAPPER_JAR" "-Dmaven.multiModuleProjectDirectory=$(cd "$(dirname "$0")" && pwd)" org.apache.maven.wrapper.MavenWrapperMain "$@"
