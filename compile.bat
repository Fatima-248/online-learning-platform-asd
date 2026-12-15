@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

echo Compiling Online Learning Platform...
if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt

for /r src %%f in (*.java) do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!">>sources.txt
)

javac -d out @sources.txt
set RESULT=%ERRORLEVEL%
del sources.txt

if %RESULT% neq 0 (
    echo.
    echo Compilation FAILED.
) else (
    echo Compilation successful. Classes are in the "out" folder.
)

if not defined NOPAUSE pause
exit /b %RESULT%
