@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d out src\almoxarifado\*.java src\almoxarifado\modelo\*.java src\almoxarifado\servico\*.java src\almoxarifado\web\*.java
if errorlevel 1 (pause & exit /b 1)
java -cp out almoxarifado.Main
pause
