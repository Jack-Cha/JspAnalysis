@echo off
chcp 65001 > nul
cd /d "D:\GitHub\JspAnalysis\JspAnalysis"
set "SRC_DIR=src\main\java"
set "OUT_DIR=bin"
if exist "%OUT_DIR%" (
    rmdir /s /q "%OUT_DIR%"
)
mkdir "%OUT_DIR%"
dir /s /b "%SRC_DIR%\*.java" > sources.txt
javac -d "%OUT_DIR%" -encoding UTF-8 @sources.txt
del sources.txt
echo Compilation finished.