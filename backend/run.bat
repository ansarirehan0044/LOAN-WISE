@echo off
setlocal
cd /d "%~dp0"
if not exist out (
  echo Compiled classes not found in out\. Run compile.bat first.
  exit /b 1
)
if /i "%~1"=="api" (
  java -cp "out;lib/*" loanwise.api.ApiServer
) else (
  java -cp "out;lib/*" loanwise.Main
)
exit /b %ERRORLEVEL%
