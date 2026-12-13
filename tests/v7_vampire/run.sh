#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 11 -d "$out" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/VampireGearRules.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/meta/MetaProgress.java tests/v7_vampire/VampireGearTest.java
java -cp "$out" VampireGearTest
