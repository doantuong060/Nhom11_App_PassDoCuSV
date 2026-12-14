@echo off
chcp 65001 >nul
title API Dong Bo AppPassDoCuSinhVien - MSSQLSERVER02
echo ============================================================================
echo   DANG KHOI DONG WEB API KET NOI ANDROID ^<--^> SQL SERVER (.\MSSQLSERVER02)
echo   Database: dbPassDoCuSinhVien
echo   Swagger:  http://localhost:5090/swagger
echo   Emulator: http://127.0.0.1:5090 (ADB Reverse) / http://10.0.2.2:5090
echo ============================================================================
if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
    "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" reverse tcp:5090 tcp:5090 >nul 2>&1
)
cd /d "%~dp0AppPassDoCuSinhVien_API"
dotnet run --no-launch-profile
pause
