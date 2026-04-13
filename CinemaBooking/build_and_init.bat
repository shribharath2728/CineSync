@echo off
set JAVA_HOME=C:\Program Files\Java\jdk-21
set JAVA_EXE="%JAVA_HOME%\bin\java.exe"
set JAVAC_EXE="%JAVA_HOME%\bin\javac.exe"

set LIBS=lib\mysql-connector-java.jar;lib\gson.jar

echo [1/3] Compiling...
if not exist bin mkdir bin
%JAVAC_EXE% -encoding UTF-8 -cp "%LIBS%" -d bin src\db\*.java src\models\*.java src\web\*.java src\Main.java
if %ERRORLEVEL% NEQ 0 (
    echo Compilation FAILED
    exit /b %ERRORLEVEL%
)

echo [2/3] Verification Run...
%JAVA_EXE% -cp "bin;%LIBS%" Main dummy-run
echo [3/3] Done.
pause
