#!/usr/bin/env bash
set -euo pipefail

MAIN_CLASS="dev.hollowforge.app.MainApp"
MODULE_PATH="dev.hollowforge"

BASEDIR="$(dirname "$0")"
TARGET="$BASEDIR/src/target/classes"
M2_REPO="$HOME/.m2/repository"
JFX_VER="25"

# JavaFX module path
JFX_MODS="$M2_REPO/org/openjfx/javafx-controls/$JFX_VER/javafx-controls-$JFX_VER-linux.jar"
JFX_MODS="$JFX_MODS:$M2_REPO/org/openjfx/javafx-graphics/$JFX_VER/javafx-graphics-$JFX_VER-linux.jar"
JFX_MODS="$JFX_MODS:$M2_REPO/org/openjfx/javafx-base/$JFX_VER/javafx-base-$JFX_VER-linux.jar"
JFX_MODS="$JFX_MODS:$M2_REPO/org/openjfx/javafx-fxml/$JFX_VER/javafx-fxml-$JFX_VER-linux.jar"
JFX_MODS="$JFX_MODS:$M2_REPO/org/openjfx/javafx-media/$JFX_VER/javafx-media-$JFX_VER-linux.jar"
JFX_MODS="$JFX_MODS:$M2_REPO/org/openjfx/javafx-web/$JFX_VER/javafx-web-$JFX_VER-linux.jar"

# Other deps (non-modular jars go on --patch-module or upgrade-module-path)
JSON_JAR="$M2_REPO/org/json/json/20231013/json-20231013.jar"

exec java \
    --module-path "$JFX_MODS:$TARGET" \
    --add-modules "$MODULE_PATH" \
    --patch-module "$MODULE_PATH=$JSON_JAR" \
    "$MAIN_CLASS"
