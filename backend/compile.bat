@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"
if not exist out mkdir out
set "SRC_LIST=%TEMP%\loanwise_sources.txt"
(for /r "src" %%f in (*.java) do (
  set "P=%%f"
  set "P=!P:\=/!"
  echo "!P!"
)) > "%SRC_LIST%"
javac -cp ".;lib/*" -d out @"%SRC_LIST%"
set "ERR=%ERRORLEVEL%"
if exist "%SRC_LIST%" del "%SRC_LIST%"
if %ERR% neq 0 (
  echo Compilation failed with exit code %ERR%.
  exit /b %ERR%
)
echo Compilation succeeded. Output written to out\
exit /b 0
