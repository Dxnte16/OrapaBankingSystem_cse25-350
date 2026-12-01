#!/bin/bash
# Builds, then runs the integration test (plain Java, no window needed).
set -e
bash build.sh
java --module-path lib/javafx-linux --add-modules javafx.controls \
  -cp bin:lib/h2-2.2.224.jar bank.IntegrationTest
