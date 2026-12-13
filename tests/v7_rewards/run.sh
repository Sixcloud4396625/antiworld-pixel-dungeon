#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 11 -d "$out" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/V7Rules.java tests/v7_rewards/V7RulesTest.java
java -cp "$out" V7RulesTest
