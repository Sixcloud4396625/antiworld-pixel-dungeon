#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -Xlint:all -d "$out" "$src/routes/RouteRegistry.java" "$src/routes/RouteRun.java" "$src/meta/MetaProgress.java" tests/routes/RouteRegistryTest.java
java -cp "$out" RouteRegistryTest
javac --release 11 -Xlint:all -d "$out" "$src/content/MirrorRules.java" tests/routes/MirrorRulesTest.java
java -cp "$out" MirrorRulesTest
javac --release 11 -d "$out" "$src/routes/RagnarokDepthRules.java" "$src/levels/RoomGraphAPI.java" "$src/levels/AncientSewerLayout.java" "$src/levels/WalkingCityLayout.java" "$src/levels/SkyIslandGraphAPI.java" "$src/levels/FinalRegionLayout.java" tests/routes/RagnarokDebtTest.java
java -cp "$out" RagnarokDebtTest

# Verify that presentation metadata never changes eligibility rules.
javac --release 11 -d "$out" "$src/meta/MetaProgress.java" "$src/meta/HardRewardRules.java" tests/routes/UnlockBookMetadataTest.java
java -cp "$out" UnlockBookMetadataTest

sh tests/routes/run_extra_geometry.sh
