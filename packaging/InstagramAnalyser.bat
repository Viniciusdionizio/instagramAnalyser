@echo off
cd /d "%~dp0"
where java >nul 2>&1
if errorlevel 1 (
  echo Java 17 ou superior nao encontrado.
  echo Instale o JRE ou JDK e tente novamente.
  pause
  exit /b 1
)
start "" javaw -jar "InstagramAnalyser.jar"
