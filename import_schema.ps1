$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$env:MYSQL_PWD = "root"

$sql = [System.IO.File]::ReadAllText("f:\claude\bTowB\trading-platform\doc\sql\schema.sql", [System.Text.Encoding]::UTF8)
$sql | & "C:\mysql\bin\mysql.exe" -u root trading_platform --default-character-set=utf8mb4

Write-Host "Tables created successfully!"
