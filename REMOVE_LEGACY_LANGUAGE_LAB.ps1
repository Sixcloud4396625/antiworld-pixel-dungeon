# Run from the project root after extracting the Journal Overhaul patch.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (!(Test-Path 'tools/languages/data/concepts.tsv')) { throw 'Offline language corpus is missing; extract the complete patch first.' }
$legacy = @(
    'core/src/main/assets/apd/language',
    'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/AncientLexicon.java',
    'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/AncientLanguageLibrary.java',
    'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/windows/WndLanguageLab.java'
)
foreach ($path in $legacy) { if (Test-Path -LiteralPath $path) { Remove-Item -LiteralPath $path -Recurse -Force } }
Write-Host 'Legacy in-game translator and bilingual assets removed.'
