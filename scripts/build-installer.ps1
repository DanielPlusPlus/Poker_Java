param(
    [switch]$SkipNsis
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $projectRoot

$maven = Get-Command mvn.cmd -ErrorAction SilentlyContinue
if($null -eq $maven) {
    $knownMaven = "D:\Programy\IntelliJ\plugins\maven\lib\maven3\bin\mvn.cmd"
    if(Test-Path $knownMaven) {
        $mavenPath = $knownMaven
    } else {
        throw "Maven was not found. Install Maven or add mvn.cmd to PATH."
    }
} else {
    $mavenPath = $maven.Source
}

$javaHome = $env:JAVA_HOME
if([string]::IsNullOrWhiteSpace($javaHome) -or -not (Test-Path (Join-Path $javaHome "bin\jpackage.exe"))) {
    $javaHome = "C:\Users\PC\.jdks\openjdk-21.0.2"
}
$jpackage = Join-Path $javaHome "bin\jpackage.exe"
if(-not (Test-Path $jpackage)) {
    throw "JDK 21 jpackage.exe was not found. Set JAVA_HOME to a JDK 21 installation."
}

$nsis = Get-Command makensis.exe -ErrorAction SilentlyContinue
if($null -eq $nsis -and -not $SkipNsis) {
    $nsisExe = @(
        "D:\Programy\NSIS\makensis.exe",
        "C:\Program Files (x86)\NSIS\makensis.exe",
        "C:\Program Files\NSIS\makensis.exe"
    ) | Where-Object { Test-Path $_ } | Select-Object -First 1
    if($null -eq $nsisExe) {
        throw "NSIS was not found. Install NSIS or run this script with -SkipNsis to build only the application image."
    }
} elseif($null -ne $nsis) {
    $nsisExe = $nsis.Source
}

& $mavenPath clean package dependency:copy-dependencies "-DincludeScope=runtime" "-DoutputDirectory=target/package-input"
if($LASTEXITCODE -ne 0) {
    throw "Maven build failed with exit code $LASTEXITCODE."
}

$packageInput = Join-Path $projectRoot "target\package-input"
Copy-Item "target\Poker.jar" $packageInput -Force
Copy-Item "assets" (Join-Path $packageInput "assets") -Recurse -Force

$imageDirectory = Join-Path $projectRoot "target\jpackage"
if(Test-Path $imageDirectory) {
    Remove-Item -LiteralPath $imageDirectory -Recurse -Force
}
New-Item -ItemType Directory -Path $imageDirectory | Out-Null

$jpackageArgs = @(
    "--type", "app-image",
    "--name", "POKER",
    "--app-version", "1.0.0",
    "--input", $packageInput,
    "--dest", $imageDirectory,
    "--main-jar", "Poker.jar",
    "--main-class", "main.Main",
    "--icon", "assets\images\icons\icon.ico",
    "--add-launcher", "PokerSecondPlayer=PokerSecondPlayer.properties"
)
& $jpackage @jpackageArgs
if($LASTEXITCODE -ne 0) {
    throw "jpackage failed with exit code $LASTEXITCODE."
}

if(-not $SkipNsis) {
    & $nsisExe "Poker.nsi"
    if($LASTEXITCODE -ne 0) {
        throw "NSIS failed with exit code $LASTEXITCODE."
    }
    Write-Output "Installer created at $projectRoot\PokerInstaller.exe"
} else {
    Write-Output "Application image created at $imageDirectory\POKER"
}