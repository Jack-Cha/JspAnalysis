@echo off
chcp 65001 >nul
echo ================================
echo JSP Analysis - 컴파일 스크립트
echo ================================
echo.

echo 기존 빌드 폴더 정리 중...
if exist out rmdir /s /q out
mkdir out

echo.
echo Java 소스 파일 컴파일 중...
dir /s /b src\main\java\*.java > sources.txt

javac -encoding UTF-8 -d out @sources.txt

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ================================
    echo 컴파일 완료!
    echo ================================
    del sources.txt
) else (
    echo.
    echo ================================
    echo 컴파일 실패!
    echo ================================
    del sources.txt
    exit /b 1
)
