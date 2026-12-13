$ErrorActionPreference = "Stop"
Push-Location (Join-Path $PSScriptRoot "../..")
$out = Join-Path ([System.IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
try {
    New-Item -ItemType Directory $out | Out-Null
    $j = "core/src/main/java/com/shatteredpixel/shatteredpixeldungeon"
    $u = "SPD-classes/src/main/java/com/watabou/utils"
    javac --release 11 -d $out "$u/BArray.java" "$u/PathFinder.java" "$j/content/V7Rules.java" "$j/actors/hero/GiantPathing.java" "tests/giant_hotfix/GiantHotfixTest.java"
    if ($LASTEXITCODE -ne 0) { throw "javac failed" }
    java -cp $out GiantHotfixTest
    if ($LASTEXITCODE -ne 0) { throw "tests failed" }
} finally { Remove-Item -Recurse -Force $out; Pop-Location }
