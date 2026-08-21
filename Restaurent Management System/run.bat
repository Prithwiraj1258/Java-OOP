@echo off
echo ==========================================================
echo   Launching Smart Restaurant Management System (SRMS)
echo ==========================================================
if not exist "bin" (
    echo Compiling Java source files...
    mkdir bin
    javac -d bin -sourcepath src src\com\srms\Main.java
)
java -cp bin com.srms.Main
pause

