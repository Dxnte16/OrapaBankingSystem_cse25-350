#!/bin/bash
# Runs once when the Codespace is created: libraries JavaFX needs on Linux, then the JavaFX jars.
sudo apt-get update -y || true
sudo apt-get install -y libgtk-3-0 libxtst6 libxxf86vm1 libgl1 libasound2 fonts-dejavu || true
bash download-javafx.sh
