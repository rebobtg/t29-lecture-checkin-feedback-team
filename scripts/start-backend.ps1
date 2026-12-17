$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$envPath = Join-Path $projectRoot '.env'
if (Test-Path -LiteralPath $envPath) {
    foreach ($line in Get-Content -LiteralPath $envPath -Encoding UTF8) {
        if ($line -match '^\s*#' -or [string]::IsNullOrWhiteSpace($line)) { continue }
        $parts = $line.Split('=', 2)
        if ($parts.Length -ne 2 -or $parts[0].Trim() -notmatch '^[A-Z][A-Z0-9_]*$') { throw 'Invalid .env line.' }
        [Environment]::SetEnvironmentVariable($parts[0].Trim(), $parts[1].Trim(), 'Process')
    }
}
foreach ($key in @('DB_URL','DB_USERNAME','DB_PASSWORD','JWT_SECRET')) {
    $value = [Environment]::GetEnvironmentVariable($key, 'Process')
    if ([string]::IsNullOrWhiteSpace($value) -or $value.StartsWith('REPLACE_')) { throw "Configure $key in .env or environment first." }
}
$jar = Join-Path $projectRoot 'backend/target/t29-backend.jar'
if (!(Test-Path -LiteralPath $jar)) { $jar = Join-Path $projectRoot 'release/t29-backend.jar' }
if (!(Test-Path -LiteralPath $jar)) { throw 'Run mvn package inside backend first.' }
$previousPreference = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$version = (& java -version 2>&1 | Out-String)
$versionExitCode = $LASTEXITCODE
$ErrorActionPreference = $previousPreference
if ($versionExitCode -ne 0) { throw 'Java was not found. Check JAVA_HOME and PATH.' }
if ($version -notmatch 'version "21\.') { throw 'Java 21 is required. Check JAVA_HOME and PATH.' }
Push-Location $projectRoot
try { & java -jar $jar } finally { Pop-Location }
