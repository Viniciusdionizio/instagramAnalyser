@echo off
setlocal EnableDelayedExpansion
set "PREV_DIR="
pushd "%~dp0" >nul
if errorlevel 1 goto failpath
set "PREV_DIR=1"

set "JAVAC_EXE="
for /f "delims=" %%j in ('where javac 2^>nul') do if not defined JAVAC_EXE set "JAVAC_EXE=%%j"
if not defined JAVAC_EXE goto nojdk
for %%d in ("%JAVAC_EXE%") do set "JAVA_EXE=%%~dpdjava.exe"

if not exist bin mkdir bin
del /q sources.txt 2>nul

> sources.txt (
  for %%f in (src\*.java) do (
    set "SOURCE=%%f"
    @echo "!SOURCE:\=/!"
  )
  for /r src\modelo %%f in (*.java) do (
    set "SOURCE=%%f"
    @echo "!SOURCE:\=/!"
  )
  for /r src\ui %%f in (*.java) do (
    set "SOURCE=%%f"
    @echo "!SOURCE:\=/!"
  )
)

"%JAVAC_EXE%" --release 17 -encoding UTF-8 -cp "lib/*" -d bin @sources.txt
set "COMPILE_STATUS=%errorlevel%"
if exist sources.txt del /q sources.txt
if not "%COMPILE_STATUS%"=="0" goto fail

"%JAVA_EXE%" -cp "bin;lib/*" InstagramAnalyserMain
set "RUN_STATUS=%errorlevel%"
if not "%RUN_STATUS%"=="0" goto fail

if defined PREV_DIR popd
endlocal
exit /b 0

:nojdk
echo JDK 17 ou superior nao encontrado.
goto fail

:failpath
echo Nao foi possivel abrir a pasta do projeto.
goto fail

:fail
echo Verifique se o JDK 17 ou superior esta instalado e tente novamente.
pause
if defined PREV_DIR popd
endlocal
exit /b 1
