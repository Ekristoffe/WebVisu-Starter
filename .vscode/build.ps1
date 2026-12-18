$ErrorActionPreference = "Stop"

Set-Location (Split-Path $PSScriptRoot -Parent)

$outputDir = "build/vscode-classes"

New-Item -ItemType Directory -Force $outputDir | Out-Null

$files = Get-ChildItem "src" -Recurse -Filter "*.java" |
    Select-Object -ExpandProperty FullName

if (-not $files) {
    throw "No Java source files found"
}

$files | Set-Content -Encoding Default "build/vscode-sources.txt"

$javac = Join-Path $env:JAVA_HOME "bin/javac.exe"

& $javac `
    -source 8 `
    -target 8 `
    -encoding UTF-8 `
    -d $outputDir `
    "@build/vscode-sources.txt"

if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed"
}

# Copy resources
$srcRoot = (Resolve-Path "src").Path

Get-ChildItem "src" -Recurse -File |
    Where-Object {
        $_.Extension -notin @(".java", ".form")
    } |
    ForEach-Object {

        $relative = $_.FullName.Substring($srcRoot.Length + 1)
        $destination = Join-Path $outputDir $relative

        New-Item -ItemType Directory -Force `
            (Split-Path $destination) | Out-Null

        Copy-Item $_.FullName $destination -Force
    }

Write-Host "WebVisu build completed."