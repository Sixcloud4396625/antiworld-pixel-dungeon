#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
j=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
u=SPD-classes/src/main/java/com/watabou/utils
javac --release 11 -d "$out" "$u/BArray.java" "$u/PathFinder.java" "$j/content/V7Rules.java" "$j/actors/hero/GiantPathing.java" tests/giant_hotfix/GiantHotfixTest.java
java -cp "$out" GiantHotfixTest
