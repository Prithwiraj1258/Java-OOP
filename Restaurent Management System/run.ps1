Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "  Launching Smart Restaurant Management System (SRMS)" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

if (-not (Test-Path "bin")) {
    Write-Host "Compiling Java source code..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Path "bin" | Out-Null
    javac -d bin -sourcepath src (Get-ChildItem -Recurse -Filter *.java src).FullName
}

java -cp bin com.srms.Main
