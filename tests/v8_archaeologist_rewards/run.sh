#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
if command -v javac >/dev/null 2>&1; then
  JAVAC="javac"
else
  # The managed Linux image exposes the compiler module but not the javac shim.
  JAVAC="java --add-modules jdk.compiler com.sun.tools.javac.Main"
fi
$JAVAC -Xlint:all -d "$out" \
  core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/ArchaeologistRewardRules.java \
  core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/meta/MetaProgress.java \
  tests/v8_archaeologist_rewards/ArchaeologistRewardsTest.java
java -cp "$out" ArchaeologistRewardsTest

python3 art_matrices/archaeologist_rewards/build_assets.py >/dev/null
echo "PASS Archaeologist reward matrix validation"
