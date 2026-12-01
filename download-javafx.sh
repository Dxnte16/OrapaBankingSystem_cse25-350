#!/bin/bash
# Downloads the JavaFX 21 Linux jars from Maven Central into lib/javafx-linux (not committed to git).
set -e
V=21.0.5
D=lib/javafx-linux
mkdir -p "$D"
for m in base graphics controls; do
  F="$D/javafx-$m-$V-linux.jar"
  [ -f "$F" ] || curl -fsSL -o "$F" "https://repo1.maven.org/maven2/org/openjfx/javafx-$m/$V/javafx-$m-$V-linux.jar"
done
echo "JavaFX jars are in $D"
