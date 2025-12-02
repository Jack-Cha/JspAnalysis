@echo off
chcp 65001 >nul
echo ========================================
echo JSP 파일 일괄 렌더링
echo ========================================
echo.

if "%1"=="" (
    echo 사용법: render_batch.bat [폴더경로]
    echo.
    echo 지정된 폴더의 모든 JSP 파일을 렌더링합니다.
    echo.
    echo 예제:
    echo   render_batch.bat C:\project\webapp\jsp
    echo   render_batch.bat .
    echo.
    set FOLDER_PATH=.
    echo 기본값: 현재 폴더 사용
) else (
    set FOLDER_PATH=%1
)

if not exist "%FOLDER_PATH%" (
    echo 오류: 폴더를 찾을 수 없습니다 - %FOLDER_PATH%
    exit /b 1
)

echo 대상 폴더: %FOLDER_PATH%
echo.

set COUNT=0
for %%f in ("%FOLDER_PATH%\*.jsp") do (
    set /a COUNT+=1
    echo [!COUNT!] 렌더링: %%~nxf
    java -cp bin com.jspanalysis.JspAnalysisMain "%%f" render-all
    echo.
)

if %COUNT%==0 (
    echo JSP 파일을 찾을 수 없습니다.
) else (
    echo ========================================
    echo 완료: %COUNT%개 파일 렌더링됨
    echo ========================================
    echo.
    echo 출력 파일 위치: out 폴더
    echo.
    dir /b out\*_rendered.*
)

echo.
pause
