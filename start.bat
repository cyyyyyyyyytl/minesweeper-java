@echo off
title Minesweeper

set JAVA=C:\Program Files\Microsoft\jdk-17.0.19.10-hotspot\bin\java.exe
set BASEDIR=%~dp0

if not exist "%JAVA%" (
    echo Error: Java not found!
    pause
    exit /b 1
)

set JAR=
if exist "%BASEDIR%minesweeper-java-1.0.0.jar" set JAR=%BASEDIR%minesweeper-java-1.0.0.jar
if exist "%BASEDIR%target\minesweeper-java-1.0.0.jar" set JAR=%BASEDIR%target\minesweeper-java-1.0.0.jar

if "%JAR%"=="" (
    echo Error: minesweeper-java-1.0.0.jar not found!
    pause
    exit /b 1
)

set MODPATH=C:\Users\Administrator\.m2\repository\org\openjfx
"%JAVA%" --module-path "%MODPATH%\javafx-controls\21.0.1\javafx-controls-21.0.1-win.jar;%MODPATH%\javafx-graphics\21.0.1\javafx-graphics-21.0.1-win.jar;%MODPATH%\javafx-base\21.0.1\javafx-base-21.0.1-win.jar;%MODPATH%\javafx-fxml\21.0.1\javafx-fxml-21.0.1-win.jar;%MODPATH%\javafx-media\21.0.1\javafx-media-21.0.1-win.jar" --add-modules javafx.controls,javafx.fxml,javafx.media -jar "%JAR%"
pause
