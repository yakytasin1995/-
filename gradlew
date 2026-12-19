#!/bin/sh

# Упрощённый gradlew: запускает GradleWrapperMain из gradle-wrapper.jar
APP_HOME=$(cd "$(dirname "$0")" && pwd -P) || exit
JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

if [ ! -f "$JAR" ]; then
    echo "gradle-wrapper.jar не найден. Скачайте его или используйте workflow на GitHub." >&2
    exit 1
fi

exec java -classpath "$JAR" org.gradle.wrapper.GradleWrapperMain "$@"
