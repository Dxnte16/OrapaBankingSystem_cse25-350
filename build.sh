#!/bin/bash
# Compiles the whole project into the bin folder.
set -e
bash download-javafx.sh
mkdir -p bin
javac --module-path lib/javafx-linux --add-modules javafx.controls \
  -cp lib/h2-2.2.224.jar -d bin \
  $(find src/main/java src/test/java -name "*.java")
echo "Build finished"
