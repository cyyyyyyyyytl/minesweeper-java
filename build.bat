@echo off
echo ========================================
echo   Java 扫雷 - 打包脚本
echo ========================================
echo.

set MAVEN_HOME=C:\Users\Administrator\Desktop\apache-maven-3.9.6
set PATH=%MAVEN_HOME%\bin;%PATH%

echo [1/3] Maven 打包...
cd /d C:\Users\Administrator\Desktop\minesweeper-java
call mvn clean package -q -DskipTests
if %ERRORLEVEL% neq 0 (
    echo 打包失败！
    pause
    exit /b 1
)
echo     完成: target\minesweeper-java-1.0.0.jar
echo.

echo [2/3] jpackage 生成安装包...
set JAVAFX_SDK=C:\Users\Administrator\.m2\repository\org\openjfx
set CP=target\minesweeper-java-1.0.0.jar;%JAVAFX_SDK%\javafx-controls\21.0.1\javafx-controls-21.0.1-win.jar;%JAVAFX_SDK%\javafx-graphics\21.0.1\javafx-graphics-21.0.1-win.jar;%JAVAFX_SDK%\javafx-base\21.0.1\javafx-base-21.0.1-win.jar;%JAVAFX_SDK%\javafx-fxml\21.0.1\javafx-fxml-21.0.1-win.jar;%JAVAFX_SDK%\javafx-media\21.0.1\javafx-media-21.0.1-win.jar

jpackage ^
    --type app-image ^
    --name "扫雷" ^
    --main-class com.minesweeper.Main ^
    --main-jar target\minesweeper-java-1.0.0.jar ^
    --classpaths %CP% ^
    --dest target\installer ^
    --win-console ^
    --java-options "-Dfile.encoding=UTF-8" ^
    --icon NUL

if %ERRORLEVEL% neq 0 (
    echo jpackage失败，尝试直接生成JAR启动脚本...
    goto :makescript
)

echo     完成: target\installer\
echo.

:makescript
echo [3/3] 生成启动脚本...
(
echo @echo off
echo cd /d "%%~dp0"
echo java --module-path "C:\Users\Administrator\.m2\repository\org\openjfx\javafx-controls\21.0.1\javafx-controls-21.0.1-win.jar;C:\Users\Administrator\.m2\repository\org\openjfx\javafx-graphics\21.0.1\javafx-graphics-21.0.1-win.jar;C:\Users\Administrator\.m2\repository\org\openjfx\javafx-base\21.0.1\javafx-base-21.0.1-win.jar;C:\Users\Administrator\.m2\repository\org\openjfx\javafx-fxml\21.0.1\javafx-fxml-21.0.1-win.jar;C:\Users\Administrator\.m2\repository\org\openjfx\javafx-media\21.0.1\javafx-media-21.0.1-win.jar" --add-modules javafx.controls,javafx.fxml,javafx.media -jar "target\minesweeper-java-1.0.0.jar"
echo pause
) > target\启动扫雷.bat

echo     完成: target\启动扫雷.bat
echo.
echo ========================================
echo   打包完成！
echo   - JAR: target\minesweeper-java-1.0.0.jar
echo   - 启动: target\启动扫雷.bat
echo ========================================
pause
