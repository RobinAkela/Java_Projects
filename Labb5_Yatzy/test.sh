#!/bin/sh
# Bygger projektet och kör alla JUnit-tester.
JUNIT=lib/junit-platform-console-standalone-1.14.4.jar
rm -rf out && mkdir -p out
javac -d out -cp "$JUNIT" src/*.java test/*.java || exit 1
java -jar "$JUNIT" execute --class-path out --scan-class-path --disable-banner --details=tree
