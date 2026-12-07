@echo off
REM Build 3 jar: Minecraft 26.1.x, 26.2, 26.3  ->  folder dist\
if not exist dist mkdir dist
call :build 26.1.2 0.155.2+26.1.2 "~26.1" 26.1 || exit /b 1
call :build 26.2 0.161.0+26.2 "~26.2" 26.2 || exit /b 1
call :build 26.3 0.165.0+26.3 "~26.3" 26.3 || exit /b 1
echo Selesai. Lihat folder dist\
exit /b 0

:build
call gradlew.bat clean build -Pminecraft_version=%1 -Pfabric_version=%2 -Pmc_range=%3 -Pmod_version=1.0.0+mc%4
if errorlevel 1 exit /b 1
copy /Y "build\libs\morphx-1.0.0+mc%4.jar" dist\ >nul
exit /b 0
