#!/usr/bin/env sh
# ----------------------------------------------------------------------------
# Maven Wrapper startup script (Unix)
# ----------------------------------------------------------------------------

WRAPPER_JAR="$(dirname "$0")/.mvn/wrapper/maven-wrapper.jar"
WRAPPER_PROPERTIES="$(dirname "$0")/.mvn/wrapper/maven-wrapper.properties"

if [ ! -f "$WRAPPER_JAR" ]; then
  echo "Wrapper jar not found. Downloading..."
  WURL=$(grep -E '^wrapperUrl=' "$WRAPPER_PROPERTIES" | cut -d'=' -f2-)
  curl -fsSL "$WURL" -o "$WRAPPER_JAR" || wget -q "$WURL" -O "$WRAPPER_JAR" || {
    echo "Failed to download Maven Wrapper jar"; exit 1; }
fi

JAVA_EXE=java
command -v $JAVA_EXE >/dev/null 2>&1 || { echo "Java not found on PATH. Install JDK 21+."; exit 1; }

exec $JAVA_EXE -cp "$WRAPPER_JAR" org.apache.maven.wrapper.MavenWrapperMain "$@"

