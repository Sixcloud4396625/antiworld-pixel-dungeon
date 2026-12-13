$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
try {
  New-Item -ItemType Directory $out | Out-Null
  javac --release 11 -d $out core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/VampireGearRules.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/meta/MetaProgress.java tests/v7_vampire/VampireGearTest.java
  if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
  java -cp $out VampireGearTest
  if ($LASTEXITCODE -ne 0) { throw 'test failed' }
} finally { Remove-Item -Recurse -Force $out; Pop-Location }
