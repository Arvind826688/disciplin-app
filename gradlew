#!/bin/sh
# Gradle wrapper bootstrap script
# This script will download the Gradle wrapper if not present

set -e

APP_HOME="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
WRAPPER_PROPS="$APP_HOME/gradle/wrapper/gradle-wrapper.properties"

if [ ! -f "$WRAPPER_JAR" ]; then
    echo "Downloading Gradle wrapper..."
    mkdir -p "$APP_HOME/gradle/wrapper"
    GRADLE_VERSION="8.2"
    DOWNLOAD_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
    
    # Download gradle distribution
    curl -L -o "/tmp/gradle-${GRADLE_VERSION}.zip" "$DOWNLOAD_URL"
    
    # Extract and copy wrapper jar
    unzip -q "/tmp/gradle-${GRADLE_VERSION}.zip" -d /tmp
    cp "/tmp/gradle-${GRADLE_VERSION}/lib/gradle-wrapper-${GRADLE_VERSION}.jar" "$WRAPPER_JAR" 2>/dev/null || \
    find "/tmp/gradle-${GRADLE_VERSION}" -name "gradle-wrapper*.jar" -exec cp {} "$WRAPPER_JAR" \;
    
    rm -rf "/tmp/gradle-${GRADLE_VERSION}" "/tmp/gradle-${GRADLE_VERSION}.zip"
    echo "Gradle wrapper downloaded."
fi

# Determine Java command
if [ -n "$JAVA_HOME" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi

# Run Gradle
exec "$JAVACMD" \
    -Dorg.gradle.appname="$(basename "$0")" \
    -classpath "$WRAPPER_JAR" \
    org.gradle.wrapper.GradleWrapperMain \
    "$@"
