$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory $out | Out-Null
try {
 javac --release 11 -d $out core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/V7Rules.java tests/v7_rewards/V7RulesTest.java
 if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
 java -cp $out V7RulesTest
 if ($LASTEXITCODE -ne 0) { throw 'Tests failed' }
} finally { Remove-Item -Recurse -Force $out; Pop-Location }
