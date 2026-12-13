#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
ROOT=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac -d "$OUT" "$ROOT/meta/MetaProgress.java" "$ROOT/difficulty/DifficultyProfile.java" tests/difficulty/DifficultyProfileTest.java
java -cp "$OUT" DifficultyProfileTest
