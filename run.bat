@echo off
chcp 65001 >nul
echo ================================
echo JSP Analysis - 실행 스크립트
echo ================================
echo.

if not exist out (
    echo 먼저 compile.bat을 실행하여 컴파일해주세요.
    exit /b 1
)

if "%1"=="" (
    echo 사용법: run.bat ^<JSP파일경로^> [출력형식]
    echo.
    echo 예제:
    echo   run.bat src\test\resources\sample.jsp
    echo   run.bat src\test\resources\sample.jsp html
    echo   run.bat src\test\resources\sample.jsp all
    echo.
    exit /b 1
)

java -cp out com.jspanalysis.JspAnalysisMain %*
