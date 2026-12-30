
@echo off

echo ==========================================
echo JPetStore Excel-Driven Quartz Scheduler
echo ==========================================

REM Navigate to the current project directory
cd /d "%~dp0"

echo.
echo Project Directory:
cd

echo.
echo Compiling project and starting scheduler...

call mvn clean test-compile exec:java

set "EXIT_CODE=%ERRORLEVEL%"

echo.
echo ==========================================
echo Quartz Scheduler Execution Completed
echo ==========================================

if "%EXIT_CODE%"=="0" (

    echo.
    echo Generating Allure HTML Report...

    call mvn allure:report

    if errorlevel 1 (
        echo Allure report generation failed.
    ) else (
        echo Allure report generated successfully.
        echo Location: Allure-Reports
    )

) else (

    echo Scheduler execution failed.
)

echo.
echo Execution completed.

exit /b %EXIT_CODE%
