
@echo off

echo ==========================================
echo JPetStore Demo - Local Jenkins Execution
echo ==========================================

REM Navigate to the folder containing this batch file
cd /d "%~dp0"

echo.
echo Current Project Directory:
cd

echo.
echo Starting Maven Test Execution...

call mvn clean verify
set "TEST_EXIT_CODE=%ERRORLEVEL%"

if "%TEST_EXIT_CODE%"=="0" (

    echo.
    echo ==========================================
    echo Test Execution Successful!
    echo ==========================================

    echo Allure report generated successfully.
    echo Report location: Allure-Reports

) else (

    echo.
    echo ==========================================
    echo Test Execution Failed!
    echo ==========================================

)

echo.
echo Jenkins execution completed.

exit /b %TEST_EXIT_CODE%
