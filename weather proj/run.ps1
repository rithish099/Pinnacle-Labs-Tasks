Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "AeroCast - Compiling Application..." -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

if (!(Test-Path bin)) {
    New-Item -ItemType Directory -Path bin | Out-Null
}

javac -d bin -sourcepath src src/Main.java

if ($LASTEXITCODE -eq 0) {
    Write-Host "[SUCCESS] Compilation successful." -ForegroundColor Green
    Write-Host "Launching AeroCast..." -ForegroundColor Green
    java -cp bin Main
} else {
    Write-Host "[ERROR] Compilation failed." -ForegroundColor Red
    Read-Host "Press Enter to exit..."
}
