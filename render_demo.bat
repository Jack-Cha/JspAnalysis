@echo off
chcp 65001 >nul
echo ========================================
echo JSP 화면 렌더링 데모
echo ========================================
echo.

if "%1"=="" (
    echo 사용법: render_demo.bat [JSP파일]
    echo.
    echo 예제:
    echo   render_demo.bat bin\sample.jsp
    echo.
    echo JSP 파일을 지정하지 않으면 샘플 파일을 사용합니다.
    echo.
    set JSP_FILE=bin\sample.jsp
) else (
    set JSP_FILE=%1
)

if not exist "%JSP_FILE%" (
    echo 오류: 파일을 찾을 수 없습니다 - %JSP_FILE%
    exit /b 1
)

echo 대상 파일: %JSP_FILE%
echo.

echo [1/3] HTML 렌더링 중...
java -cp bin com.jspanalysis.JspAnalysisMain "%JSP_FILE%" render-html
echo.

echo [2/3] PNG 이미지 생성 중...
java -cp bin com.jspanalysis.JspAnalysisMain "%JSP_FILE%" render-png
echo.

echo ========================================
echo 렌더링 완료!
echo ========================================
echo.
echo 출력 파일 위치: out 폴더
echo.
dir /b out\*_rendered.*
echo.

echo 생성된 파일을 여시겠습니까? (Y/N)
set /p OPEN_FILES=선택: 

if /i "%OPEN_FILES%"=="Y" (
    echo.
    echo HTML 파일 열기...
    for %%f in (out\*_rendered.html) do start "" "%%f"
    
    echo PNG 이미지 열기...
    for %%f in (out\*_rendered.png) do start "" "%%f"
)

echo.
echo 데모를 마쳤습니다.
pause
