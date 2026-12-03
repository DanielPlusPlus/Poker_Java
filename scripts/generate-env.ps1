$ErrorActionPreference = "Stop"

$url = Read-Host "Oracle JDBC URL [jdbc:oracle:thin:@//localhost:1521/xepdb1]"
if([string]::IsNullOrWhiteSpace($url)) {
    $url = "jdbc:oracle:thin:@//localhost:1521/xepdb1"
}

$username = Read-Host "Database username"
$securePassword = Read-Host "Database password" -AsSecureString
$password = [System.Net.NetworkCredential]::new("", $securePassword).Password

if \([string]::IsNullOrWhiteSpace($username) -or [string]::IsNullOrWhiteSpace($password)) {
    throw "Database username and password are required."
}

$content = @(
    "POKER_DB_URL=$url"
    "POKER_DB_USERNAME=$username"
    "POKER_DB_PASSWORD=$password"
)

Set-Content -Path ".env" -Value $content -Encoding utf8 -NoNewline
Write-Host "Created .env. It is ignored by Git."