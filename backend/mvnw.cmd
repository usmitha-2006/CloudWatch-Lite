@echo off
setlocal
set "MAVEN_HOME_DIR="
for /f "usebackq delims=" %%i in (`powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0.mvn\wrapper\bootstrap.ps1"`) do set "MAVEN_HOME_DIR=%%i"
if not defined MAVEN_HOME_DIR (
  echo Could not set up Maven. See the message above. 1>&2
  exit /b 1
)
call "%MAVEN_HOME_DIR%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
