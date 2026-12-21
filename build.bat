@echo off
cd /d "%~dp0"
call gradlew.bat build
echo.
echo Gotovo: build\libs
pause
