# Run in a dedicated PowerShell process so the connection settings last only
# for this backend session.
$ErrorActionPreference = 'Stop'
$env:SPRING_PROFILES_ACTIVE = 'mysql'
$env:MYSQL_HOST = 'rd26gs.h.filess.io'
$env:MYSQL_PORT = '3306'
$env:MYSQL_DATABASE = 'file_management_system_somelater'
$env:MYSQL_USER = 'file_management_system_somelater'

Push-Location $PSScriptRoot
try {
    if (-not $env:MYSQL_PASSWORD) {
        $secret = Read-Host 'Filess.io MySQL password' -AsSecureString
        if ($secret.Length -eq 0) { throw 'A database password is required.' }
        $env:MYSQL_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
    }
    & .\mvnw.cmd spring-boot:run
    exit $LASTEXITCODE
} finally {
    Remove-Item Env:MYSQL_PASSWORD -ErrorAction SilentlyContinue
    if ($secret) { $secret.Dispose() }
    Pop-Location
}
