#!/bin/bash
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home}"
CP=""
for j in \
  "$HOME/.m2/repository/com/h2database/h2/2.3.232/h2-2.3.232.jar" \
  "$HOME/.m2/repository/org/mindrot/jbcrypt/0.4/jbcrypt-0.4.jar" \
  "$HOME/.m2/repository/org/json/json/20240303/json-20240303.jar" \
  "$HOME/.m2/repository/org/jfree/jfreechart/1.5.5/jfreechart-1.5.5.jar" \
  "$HOME/.m2/repository/org/jfree/jcommon/1.0.24/jcommon-1.0.24.jar" \
  "$HOME/.m2/repository/com/formdev/flatlaf/3.5.4/flatlaf-3.5.4.jar" \
  "$HOME/.m2/repository/org/slf4j/slf4j-api/2.0.16/slf4j-api-2.0.16.jar" \
  "$HOME/.m2/repository/ch/qos/logback/logback-classic/1.5.12/logback-classic-1.5.12.jar" \
  "$HOME/.m2/repository/ch/qos/logback/logback-core/1.5.12/logback-core-1.5.12.jar"
do
  [ -f "$j" ] && CP="$CP$j:"
done
CP="$CP$PWD/target/classes"
exec "$JAVA_HOME/bin/java" -cp "$CP" com.mycompany.finverse.FinverseApp
