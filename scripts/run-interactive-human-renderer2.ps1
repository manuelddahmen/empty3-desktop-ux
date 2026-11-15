<#
.SYNOPSIS
    Bootstrap & Run Script (PowerShell / Windows) for:
    one.empty3.games.InteractiveHumanRenderer2

.DESCRIPTION
    Runs from nothing:
      1. Checks/installs Git (via winget if missing)
      2. Checks/installs JDK 25+ (auto-downloads portable Eclipse Temurin JDK 25 if missing)
      3. Clones https://github.com/manuelddahmen/empty3-desktop-ux.git if not already in the repo
      4. Builds and runs one.empty3.games.InteractiveHumanRenderer2 via Gradle Wrapper

.EXAMPLE
    .\run-interactive-human-renderer2.ps1 --gui --jogl
    .\run-interactive-human-renderer2.ps1 --gui --zbuffer
#>
[CmdletBinding(PositionalBinding = $false)]
param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$AppArgs
)

$ErrorActionPreference = "Stop"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$MainClass = "one.empty3.games.InteractiveHumanRenderer2"
$RepoUrl = if ($env:EMPTY3_REPO_URL) { $env:EMPTY3_REPO_URL } else { "https://github.com/manuelddahmen/empty3-desktop-ux.git" }
$TargetDir = if ($env:EMPTY3_DIR) { $env:EMPTY3_DIR } else { Join-Path (Get-Location).Path "empty3-desktop-ux" }
$RequiredJavaMajor = 25
$JdkInstallDir = Join-Path $HOME ".empty3\jdk-$RequiredJavaMajor"

if (-not $AppArgs -or $AppArgs.Count -eq 0) {
    $JoinedArgs = "--gui --jogl"
} else {
    $JoinedArgs = ($AppArgs -join " ")
}

Write-Host "==================================================================" -ForegroundColor Cyan
Write-Host " Empty3 Bootstrap (PowerShell) — $MainClass" -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan

# 1. Ensure Git is installed
if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    Write-Host "[INFO] Git not found. Installing Git via winget..." -ForegroundColor Yellow
    if (Get-Command winget -ErrorAction SilentlyContinue) {
        winget install --id Git.Git -e --source winget --accept-package-agreements --accept-source-agreements
        $env:PATH = "$env:ProgramFiles\Git\cmd;$env:LOCALAPPDATA\Programs\Git\cmd;$env:PATH"
    } else {
        throw "Git is not installed and winget is unavailable. Please install Git from https://git-scm.com/download/win"
    }
}

# 2. Ensure JDK 25+ is available
function Get-JavaMajorVersion {
    try {
        if (-not (Get-Command java -ErrorAction SilentlyContinue)) { return 0 }
        $verOutput = & java -version 2>&1 | Select-Object -First 1
        if ($verOutput -match '"(\d+)') {
            return [int]$Matches[1]
        }
    } catch {}
    return 0
}

function Use-PortableJdk {
    $javaExe = Get-ChildItem -Path $JdkInstallDir -Recurse -Filter "java.exe" -ErrorAction SilentlyContinue |
               Where-Object { $_.FullName -match "bin\\java\.exe$" } |
               Select-Object -First 1
    if ($javaExe) {
        $env:JAVA_HOME = Split-Path (Split-Path $javaExe.FullName -Parent) -Parent
        $env:PATH = "$($env:JAVA_HOME)\bin;$env:PATH"
        return $true
    }
    return $false
}

$javaMajor = Get-JavaMajorVersion
if ($javaMajor -lt $RequiredJavaMajor) {
    if (-not (Use-PortableJdk)) {
        Write-Host "[INFO] Downloading portable OpenJDK $RequiredJavaMajor to $JdkInstallDir..." -ForegroundColor Yellow
        New-Item -ItemType Directory -Force -Path $JdkInstallDir | Out-Null

        $arch = if ($env:PROCESSOR_ARCHITECTURE -eq "ARM64") { "aarch64" } else { "x64" }
        $zipPath = Join-Path $JdkInstallDir "openjdk-$RequiredJavaMajor.zip"
        $urlGa = "https://api.adoptium.net/v3/binary/latest/$RequiredJavaMajor/ga/windows/$arch/jdk/hotspot/normal/eclipse"
        $urlEa = "https://api.adoptium.net/v3/binary/latest/$RequiredJavaMajor/ea/windows/$arch/jdk/hotspot/normal/eclipse"

        try {
            Invoke-WebRequest -Uri $urlGa -OutFile $zipPath -UseBasicParsing
        } catch {
            Write-Host "[INFO] GA build not found on mirror, downloading EA build..." -ForegroundColor Yellow
            Invoke-WebRequest -Uri $urlEa -OutFile $zipPath -UseBasicParsing
        }

        Expand-Archive -Path $zipPath -DestinationPath $JdkInstallDir -Force
        Remove-Item -Path $zipPath -Force -ErrorAction SilentlyContinue

        if (-not (Use-PortableJdk)) {
            throw "Failed to configure portable OpenJDK $RequiredJavaMajor in $JdkInstallDir"
        }
    }
}

$javaVersionLine = (& java -version 2>&1 | Select-Object -First 1)
Write-Host "[OK] Using Java: $javaVersionLine" -ForegroundColor Green

# 3. Locate or clone empty3-desktop-ux repository
$ScriptDir = if ($PSScriptRoot) { $PSScriptRoot } else { (Get-Location).Path }
$ParentDir = Split-Path $ScriptDir -Parent

if ((Test-Path ".\gradlew.bat") -and (Test-Path ".\build.gradle")) {
    $ProjectDir = (Get-Location).Path
} elseif ($ParentDir -and (Test-Path (Join-Path $ParentDir "gradlew.bat")) -and (Test-Path (Join-Path $ParentDir "build.gradle"))) {
    $ProjectDir = $ParentDir
} else {
    if (Test-Path (Join-Path $TargetDir ".git")) {
        Write-Host "[INFO] Updating existing repository in $TargetDir..." -ForegroundColor Cyan
        & git -C $TargetDir pull --ff-only
    } else {
        Write-Host "[INFO] Cloning $RepoUrl into $TargetDir..." -ForegroundColor Cyan
        & git clone $RepoUrl $TargetDir
    }
    $ProjectDir = $TargetDir
}

Push-Location $ProjectDir
try {
    # 4. Run InteractiveHumanRenderer2 via Gradle Wrapper
    Write-Host "[INFO] Launching $MainClass with args: $JoinedArgs" -ForegroundColor Green
    & .\gradlew.bat runClass `
        "-PclassName=$MainClass" `
        "-Pargs=$JoinedArgs" `
        "-Dorg.gradle.java.installations.auto-download=true"
} finally {
    Pop-Location
}
