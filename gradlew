#!/bin/sh

# Gradle wrapper script
# Downloads and runs Gradle 8.7

set -e

APP_HOME=$(cd "$(dirname "$0")" && pwd)
APP_BASE_NAME=$(basename "$0")

# Find Java
if [ -n "$JAVA_HOME" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
elif command -v java >/dev/null 2>&1; then
    JAVACMD="java"
else
    echo "ERROR: JAVA_HOME is not set and 'java' is not in your PATH." >&2
    exit 1
fi

# Wrapper properties
WRAPPER_PROPERTIES="$APP_HOME/gradle/wrapper/gradle-wrapper.properties"
DISTRIBUTION_URL=$(grep '^distributionUrl=' "$WRAPPER_PROPERTIES" | cut -d= -f2- | tr -d '\\')

# Gradle installation directory
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
GRADLE_DIST="$GRADLE_USER_HOME/wrapper/dists"
GRADLE_VERSION=$(echo "$DISTRIBUTION_URL" | sed 's/.*gradle-\([0-9.]*\)-bin.zip/\1/')
GRADLE_HOME="$GRADLE_DIST/gradle-$GRADLE_VERSION"

# Download Gradle if not installed
if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
    mkdir -p "$GRADLE_DIST"
    echo "Downloading Gradle $GRADLE_VERSION..."
    if command -v curl >/dev/null 2>&1; then
        curl -fsSL "$DISTRIBUTION_URL" -o "$GRADLE_DIST/gradle-$GRADLE_VERSION-bin.zip"
    elif command -v wget >/dev/null 2>&1; then
        wget -q "$DISTRIBUTION_URL" -O "$GRADLE_DIST/gradle-$GRADLE_VERSION-bin.zip"
    else
        echo "ERROR: Neither curl nor wget is available." >&2
        exit 1
    fi
    echo "Installing Gradle $GRADLE_VERSION..."
    if command -v unzip >/dev/null 2>&1; then
        unzip -q "$GRADLE_DIST/gradle-$GRADLE_VERSION-bin.zip" -d "$GRADLE_DIST"
    else
        echo "ERROR: unzip is not available." >&2
        exit 1
    fi
    rm -f "$GRADLE_DIST/gradle-$GRADLE_VERSION-bin.zip"
fi

# Run Gradle
exec "$GRADLE_HOME/bin/gradle" --project-dir "$APP_HOME" "$@"
