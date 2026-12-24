@echo off
echo.
echo ========================================
echo Activating virtual environment...
echo ========================================
echo.

call venv\Scripts\activate.bat

if errorlevel 1 (
    echo [ERROR] Could not activate virtual environment!
    pause
    exit /b 1
)

echo.
echo ========================================
echo Building FlashCards (ONE-FILE mode)...
echo ========================================
echo.

pyinstaller --clean Flash_Cards_main_v8.spec

if errorlevel 1 (
    echo.
    echo [ERROR] Build failed!
    pause
    exit /b 1
)

echo.
echo ========================================
echo Copying external folders...
echo ========================================
echo.

REM Copy data and help to dist folder
xcopy /E /I /Y /Q "data" "dist\data" >nul
xcopy /E /I /Y /Q "help" "dist\help" >nul

echo [OK] Flash_Cards_main_v8.exe (ONE FILE)
echo [OK] data folder
echo [OK] help folder

echo.
echo ========================================
echo Build complete!
echo.
echo Your application is in: dist\
echo.
echo Structure:
echo   Flash_Cards_main_v8.exe  (single file)
echo   data\
echo   help\
echo ========================================
echo.
pause