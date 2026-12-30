
@echo off

echo ==========================================
echo Opening JPetStore Allure Report
echo ==========================================

cd /d "%~dp0"

call mvn allure:serve
