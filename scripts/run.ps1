# Semgrep Rules: Spring Boot + MyBatis-Plus Security
# PowerShell script for Windows users

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ProjectDir = Split-Path -Parent $ScriptDir

Write-Host "=== Semgrep Rules: Spring Boot + MyBatis-Plus Security ===" -ForegroundColor Cyan
Write-Host ""

# Check if semgrep is installed
$semgrep = Get-Command semgrep -ErrorAction SilentlyContinue
if (-not $semgrep) {
    Write-Host "[ERROR] semgrep not found. Install with: pipx install semgrep" -ForegroundColor Red
    exit 1
}

Write-Host "Semgrep version: $(semgrep --version 2>&1 | Select-Object -First 1)"
Write-Host ""

# Run rules against tests
Write-Host "--- Running rules against test files ---" -ForegroundColor Yellow
semgrep --config "$ProjectDir/rules/" "$ProjectDir/tests/"

# If target directory provided, scan it too
if ($args.Count -gt 0) {
    Write-Host ""
    Write-Host "--- Running rules against target: $($args[0]) ---" -ForegroundColor Yellow
    semgrep --config "$ProjectDir/rules/" $args[0]
}
