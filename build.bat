@echo off
cd /d "%~dp0"
if not exist gradle-9.2.1 (
    echo Downloading Gradle...
    curl -L -o gradle.zip https://services.gradle.org/distributions/gradle-9.2.1-bin.zip || goto fail
    tar -xf gradle.zip || goto fail
    del gradle.zip
)
call gradle-9.2.1\bin\gradle.bat build || goto fail
echo.
echo DONE. Your mod is build\libs\spearlunge-1.0.0.jar
pause
exit /b 0
:fail
echo.
echo BUILD FAILED. Copy the error above and send it to Claude.
pause
exit /b 1
