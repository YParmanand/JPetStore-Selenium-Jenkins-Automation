@echo off

echo =====================================
echo Starting JPetStore Automation Project
echo =====================================

REM Navigate to Jenkins workspace or local project directory
if defined WORKSPACE (
    cd /d "%WORKSPACE%"
) else (
    cd /d "%~dp0"
)

echo Current Project Directory:
cd

echo Running Maven Tests...

call mvn clean verify
set "TEST_EXIT_CODE=%ERRORLEVEL%"

if "%TEST_EXIT_CODE%"=="0" (

    echo Tests completed successfully.

    REM Open Allure report only during local execution
    if not defined JENKINS_HOME (
        echo Starting Allure Report Server...
        call mvn allure:serve
    ) else (
        echo Jenkins detected. Skipping automatic Allure browser opening.
    )

) else (
    echo Test execution failed.
)

echo =====================================
echo Test Execution Completed
echo =====================================

exit /b %TEST_EXIT_CODE%