@echo off
C:\mysql\bin\mysql.exe -u root -proot --default-character-set=utf8mb4 trading_platform < "f:\claude\bTowB\trading-platform\doc\sql\schema.sql"
echo Done!
