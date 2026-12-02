<#
.SYNOPSIS
  Runs the tests, then builds the optimized Android APK into dist/.
.DESCRIPTION
  Without options the app runs on its built-in offline demo backend (dist/Medget.apk).
  With -Connect (or -ApiUrl) it talks to a live API, such as the MediFast admin panel's
  (`npm start` in medifast-admin/web), so orders, pharmacies and messages show up there.
.PARAMETER Connect
  Use this computer's LAN address, e.g. http://192.168.0.10:3000/api/v1/ (phone and computer on the same Wi-Fi).
.PARAMETER ApiUrl
  An explicit API base URL. For the Android emulator use http://10.0.2.2:3000/api/v1/
.EXAMPLE
  ./scripts/release.ps1
.EXAMPLE
  ./scripts/release.ps1 -Connect
.EXAMPLE
  ./scripts/release.ps1 -ApiUrl http://10.0.2.2:3000/api/v1/
#>
param(
    [switch]$Connect,
    [string]$ApiUrl = "",
    [int]$Port = 3000,
    [switch]$SkipTests
)
# Gradle and Java print warnings on stderr; Windows PowerShell would treat those as fatal under 'Stop'
# when output is redirected. Each step checks Gradle's exit code instead.
$ErrorActionPreference = 'Continue'
$root = Split-Path $PSScriptRoot -Parent

if ($Connect -and -not $ApiUrl) {
    $ip = Get-NetIPAddress -AddressFamily IPv4 -ErrorAction SilentlyContinue |
        Where-Object { $_.IPAddress -notmatch '^(127\.|169\.254\.)' -and $_.InterfaceAlias -notmatch 'vEthernet|VirtualBox|VMware|Loopback|WSL' -and $_.PrefixOrigin -in 'Dhcp', 'Manual' } |
        Sort-Object { $_.InterfaceAlias -match 'Wi-?Fi|Wireless' } -Descending | Select-Object -First 1
    if (-not $ip) { throw "Couldn't find this computer's LAN address. Pass -ApiUrl http://<address>:$Port/api/v1/" }
    $ApiUrl = "http://$($ip.IPAddress):$Port/api/v1/"
}
if ($ApiUrl -and -not $ApiUrl.EndsWith('/')) { $ApiUrl += '/' }

# Gradle needs a JDK 17+. Use JAVA_HOME if it's set, else the newest Eclipse Adoptium JDK installed for this user.
if (-not $env:JAVA_HOME) {
    $jdk = Get-ChildItem "$env:LOCALAPPDATA\Programs\Eclipse Adoptium" -Directory -Filter 'jdk-*' -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if ($jdk) { $env:JAVA_HOME = $jdk.FullName } else { throw "Set JAVA_HOME to a JDK 17 or newer" }
}

Push-Location $root
try {
    if (-not $SkipTests) {
        Write-Host "== Tests" -ForegroundColor Cyan
        & ./gradlew.bat :shared:testAndroidHostTest --console=plain
        if ($LASTEXITCODE -ne 0) { throw "Tests failed" }
    }

    Write-Host ("== Android release APK" + $(if ($ApiUrl) { " -> $ApiUrl" } else { " (offline demo)" })) -ForegroundColor Cyan
    $gradleArgs = @(':androidApp:assembleRelease', '--console=plain')
    if ($ApiUrl) { $gradleArgs += "-PmedgetApiUrl=$ApiUrl" }
    & ./gradlew.bat @gradleArgs
    if ($LASTEXITCODE -ne 0) { throw "Android build failed" }
} finally { Pop-Location }

New-Item -ItemType Directory -Force "$root/dist" | Out-Null
$apk = Get-ChildItem "$root/androidApp/build/outputs/apk/release/*.apk" | Select-Object -First 1
$name = if ($ApiUrl) { 'Medget-connected.apk' } else { 'Medget.apk' }
Copy-Item $apk.FullName "$root/dist/$name" -Force

Write-Host "== Done" -ForegroundColor Green
if ($ApiUrl) { Write-Host "API: $ApiUrl   (create a pharmacy account in the app, or add one in the admin panel under Customers)" -ForegroundColor Yellow }
Get-ChildItem "$root/dist" | Select-Object Name, @{ n = 'MB'; e = { [math]::Round($_.Length / 1MB, 1) } }, LastWriteTime | Format-Table -AutoSize