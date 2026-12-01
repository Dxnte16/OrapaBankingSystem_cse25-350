#!/bin/bash
# Builds, then starts the app. Open the "Desktop" port (6080) in the browser to see the window.
set -e
bash build.sh
java --module-path lib/javafx-linux --add-modules javafx.controls -Dprism.order=sw \
  -cp bin:lib/h2-2.2.224.jar bank.Main
