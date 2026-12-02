@echo off
cd /d "%~dp0"

set "JAVA_EXE="
for /f "delims=" %%j in ('where java 2^>nul') do (
    call :checkjava "%%j"
    if defined JAVA_EXE goto foundjava
)
goto nojava

:checkjava
set "CANDIDATE=%~1"
set "JAVA_VERSION="
set "JAVA_MAJOR="
set "VERSION_FILE=%TEMP%\instagramanalyser-java-version.txt"
"%CANDIDATE%" -version > "%VERSION_FILE%" 2>&1
if errorlevel 1 goto cleanup
for /f "tokens=3" %%v in ('findstr /i "version" "%VERSION_FILE%"') do set "JAVA_VERSION=%%v"
set "JAVA_VERSION=%JAVA_VERSION:"=%"
if not defined JAVA_VERSION goto cleanup
for /f "tokens=1 delims=." %%m in ("%JAVA_VERSION%") do set "JAVA_MAJOR=%%m"
if not defined JAVA_MAJOR goto cleanup
if %JAVA_MAJOR% LSS 17 goto cleanup
set "JAVA_EXE=%CANDIDATE%"
del "%VERSION_FILE%" 2>nul
exit /b 0

:cleanup
del "%VERSION_FILE%" 2>nul
exit /b 1

:foundjava
set "JAVAW_EXE="
for %%d in ("%JAVA_EXE%") do set "JAVAW_EXE=%%~dpdjavaw.exe"
if exist "%JAVAW_EXE%" (
    start "" "%JAVAW_EXE%" -jar "InstagramAnalyser.jar"
) else (
    start "" "%JAVA_EXE%" -jar "InstagramAnalyser.jar"
)
exit /b 0

:nojava
echo Java 17 ou superior nao encontrado.
echo Instale o JRE ou JDK 17 ou superior e tente novamente.
pause
exit /b 1
