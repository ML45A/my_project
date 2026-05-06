@echo off
mysql -u root -p123456 < "%~dp0db.sql"
pause
