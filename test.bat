@echo off
cd /d "%~dp0"

if not exist out (
    echo "out" folder not found. Compiling first...
    set NOPAUSE=1
    call compile.bat
    if errorlevel 1 exit /b 1
)

java -cp out com.asd.learning.test.TestRunner
set RESULT=%ERRORLEVEL%

if not defined NOPAUSE pause
exit /b %RESULT%
