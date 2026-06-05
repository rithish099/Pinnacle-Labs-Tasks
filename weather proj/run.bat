@echo off
echo ==========================================
echo AeroCast - Compiling Application...
echo ==========================================
if not exist bin mkdir bin
javac -d bin -sourcepath src src/Main.java
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed.
    pause
    exit /b %errorlevel%
)
echo [SUCCESS] Compilation successful.
echo Launching AeroCast...
java -cp bin Main
