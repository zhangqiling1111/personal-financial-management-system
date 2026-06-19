# Simple Maven Installer
# Run as Administrator

$ErrorActionPreference = "Stop"

Write-Host "Maven Installer" -ForegroundColor Green
Write-Host "================" -ForegroundColor Green

$mavenVersion = "3.9.5"
$mavenUrl = "https://dlcdn.apache.org/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
$installDir = "C:\Program Files\Apache\Maven"
$tempFile = "$env:TEMP\maven.zip"

# Create install directory
Write-Host "Creating install directory..." -ForegroundColor Yellow
if (-not (Test-Path $installDir)) {
    New-Item -ItemType Directory -Path $installDir -Force | Out-Null
}

# Download Maven
Write-Host "Downloading Maven $mavenVersion..." -ForegroundColor Yellow
Invoke-WebRequest -Uri $mavenUrl -OutFile $tempFile -UseBasicParsing

# Extract
Write-Host "Extracting..." -ForegroundColor Yellow
Expand-Archive -Path $tempFile -DestinationPath $installDir -Force

# Find extracted directory
$mavenHome = Get-ChildItem -Path $installDir -Directory | Where-Object { $_.Name -like "apache-maven-*" } | Select-Object -First 1 -ExpandProperty FullName
$mavenBin = Join-Path $mavenHome "bin"

# Set environment variables
Write-Host "Setting environment variables..." -ForegroundColor Yellow
[Environment]::SetEnvironmentVariable("MAVEN_HOME", $mavenHome, "Machine")
$path = [Environment]::GetEnvironmentVariable("Path", "Machine")
if ($path -notlike "*$mavenBin*") {
    [Environment]::SetEnvironmentVariable("Path", "$path;$mavenBin", "Machine")
}

# Cleanup
Remove-Item -Path $tempFile -Force -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "Installation complete!" -ForegroundColor Green
Write-Host "Maven installed to: $mavenHome" -ForegroundColor Cyan
Write-Host ""
Write-Host "Please restart PowerShell and run: mvn --version" -ForegroundColor Yellow


