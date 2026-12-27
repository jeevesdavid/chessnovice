$ErrorActionPreference = 'Stop'

$pomPath = Join-Path $PSScriptRoot 'engine\pom.xml'
[xml]$pom = Get-Content -Path $pomPath
$version = $pom.project.version

if ([string]::IsNullOrWhiteSpace($version)) {
    throw "Could not find <version> in $pomPath"
}

$tag = "v$version"
Write-Host "Creating tag '$tag' for current commit..."

git tag -a $tag -m "Release $tag"
if ($LASTEXITCODE -ne 0) {
    throw "git tag failed (tag '$tag' may already exist)."
}

Write-Host "Pushing tag '$tag' to origin..."
git push origin $tag
if ($LASTEXITCODE -ne 0) {
    throw "git push origin $tag failed."
}

Write-Host "Done! Tag '$tag' created and pushed to origin."
