$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$targetDir = Join-Path $repoRoot "engine\target"
$stagingDir = Join-Path $targetDir "jpackage-input"
$destDir = Join-Path $repoRoot "dist"
$appDir = Join-Path $destDir "ChessNovice"

$shadedJar = Get-ChildItem -Path $targetDir -Filter "engine-*-shaded.jar" |
    Sort-Object LastWriteTime -Descending |
    Select-Object -First 1

if (-not $shadedJar) {
    throw "No shaded JAR found in $targetDir. Run 'mvn -f engine/pom.xml package' first."
}

$version = "0.0.1"
if ($shadedJar.Name -match '^engine-(.+)-shaded\.jar$') {
    $version = $matches[1]
}

Write-Host "Packaging $($shadedJar.Name) (version $version)..."

if (Test-Path $stagingDir) {
    Remove-Item -Recurse -Force $stagingDir
}
New-Item -ItemType Directory -Force -Path $stagingDir | Out-Null
Copy-Item -Force $shadedJar.FullName $stagingDir

if (Test-Path $appDir) {
    Remove-Item -Recurse -Force $appDir
}
New-Item -ItemType Directory -Force -Path $destDir | Out-Null

jpackage `
    --type app-image `
    --name ChessNovice `
    --input $stagingDir `
    --main-jar $shadedJar.Name `
    --main-class chessnovice.engine.main.Novice `
    --win-console `
    --dest $destDir `
    --app-version $version

Write-Host "Done: $(Join-Path $appDir 'ChessNovice.exe')"
