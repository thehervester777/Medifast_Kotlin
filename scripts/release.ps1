<#
.SYNOPSIS
  Runs the tests, then builds the optimized Android APK into dist/Medget.apk.
.EXAMPLE
  ./scripts/release.ps1
#>
# Gradle and Java print warnings on stderr; Windows PowerShell would treat those as fatal under 'Stop'
# when output is redirected. Each step checks Gradle's exit code instead.
$ErrorActionPreference = 'Continue'
$root = Split-Path $PSScriptRoot -Parent

# Gradle needs a JDK 17+. Use JAVA_HOME if it's set, else the newest Eclipse Adoptium JDK installed for this user.
if (-not $env:JAVA_HOME) {
    $jdk = Get-ChildItem "$env:LOCALAPPDATA\Programs\Eclipse Adoptium" -Directory -Filter 'jdk-*' -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if ($jdk) { $env:JAVA_HOME = $jdk.FullName } else { throw "Set JAVA_HOME to a JDK 17 or newer" }
}

Push-Location $root
try {
    Write-Host "== Tests" -ForegroundColor Cyan
    & ./gradlew.bat :shared:testAndroidHostTest --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Tests failed" }

    Write-Host "== Android release APK" -ForegroundColor Cyan
    & ./gradlew.bat :androidApp:assembleRelease --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Android build failed" }
} finally { Pop-Location }

New-Item -ItemType Directory -Force "$root/dist" | Out-Null
$apk = Get-ChildItem "$root/androidApp/build/outputs/apk/release/*.apk" | Select-Object -First 1
Copy-Item $apk.FullName "$root/dist/Medget.apk" -Force

Write-Host "== Done" -ForegroundColor Green
Get-ChildItem "$root/dist" | Select-Object Name, @{ n = 'MB'; e = { [math]::Round($_.Length / 1MB, 1) } }, LastWriteTime | Format-Table -AutoSize
