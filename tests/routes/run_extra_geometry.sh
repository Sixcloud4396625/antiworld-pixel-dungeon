#!/bin/sh
# Compile the actual geometry adapter without libGDX. These stubs only replace
# storage, the RNG and the level type tags; they do not implement geometry.
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT HUP INT TERM
pkg=com/shatteredpixel/shatteredpixeldungeon
src=core/src/main/java/$pkg
mkdir -p "$out/$pkg/levels" "$out/$pkg/routes" "$out/com/watabou/utils" "$out/classes"
cat > "$out/$pkg/levels/Level.java" <<'JAVA'
package com.shatteredpixel.shatteredpixeldungeon.levels;
public class Level {
    public int[] map; public int viewDistance; private int w,h;
    public void setSize(int w,int h){this.w=w;this.h=h;map=new int[w*h];}
    public int width(){return w;}public int height(){return h;}public int length(){return map.length;}
}
class AncientSewerLevel extends Level {}
class AncientExpansionLevel extends AncientSewerLevel {int kind(){return 1;}}
class WalkingCityLevel extends AncientExpansionLevel {}
class ParadiseCityLevel extends AncientExpansionLevel {}
class FinalDesertLevel extends AncientExpansionLevel {}
class CatacombLevel extends Level {}
class RatCityLevel extends Level {}
class ForgeLevel extends RatCityLevel {}
class JasgLevel extends Level {}
class AlienLevel extends Level {}
class SaucerLevel extends Level {}
class ReactorLevel extends Level {}
class CityOfTearsLevel extends Level {}
class GardenersTowerLevel extends Level {}
JAVA
cat > "$out/$pkg/Dungeon.java" <<'JAVA'
package com.shatteredpixel.shatteredpixeldungeon;
public class Dungeon {public static int depth;}
JAVA
cat > "$out/$pkg/routes/RagnarokRoutes.java" <<'JAVA'
package com.shatteredpixel.shatteredpixeldungeon.routes;
public class RagnarokRoutes {public static int base(int d){return RagnarokDepthRules.base(d);}}
JAVA
cat > "$out/com/watabou/utils/Random.java" <<'JAVA'
package com.watabou.utils;
public class Random {private static java.util.Random rng;public static void seed(long s){rng=new java.util.Random(s);}public static int Int(int n){return rng.nextInt(n);}public static long Long(){return rng.nextLong();}}
JAVA
javac --release 11 -d "$out/classes" \
  "$out/$pkg/levels/Level.java" "$out/$pkg/Dungeon.java" "$out/$pkg/routes/RagnarokRoutes.java" "$out/com/watabou/utils/Random.java" \
  "$src/routes/RagnarokDepthRules.java" "$src/levels/Terrain.java" \
  "$src/levels/RagnarokExtraGeometry.java" "$src/levels/RoomGraphAPI.java" \
  "$src/levels/AncientSewerLayout.java" "$src/levels/WalkingCityLayout.java" "$src/levels/SkyIslandGraphAPI.java" \
  "$src/levels/ForgeRules.java" "$src/levels/FinalRegionLayout.java" "$src/levels/CatacombLayout.java" "$src/levels/RatCityLayout.java" \
  "$src/levels/builders/RegionalBuilder.java" "$src/levels/builders/DungeonStructureBuilder.java" "$src/levels/builders/ReactorBuilder.java" \
  tests/routes/RagnarokExtraGeometryTest.java
java -Xmx512m -cp "$out/classes" com.shatteredpixel.shatteredpixeldungeon.levels.RagnarokExtraGeometryTest
