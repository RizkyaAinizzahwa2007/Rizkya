@echo off
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
echo Mengompilasi proyek FariqOrganizer...
javac --release 8 -encoding UTF-8 -cp "lib/*" -d build/classes src/com/fariqorganizer/MainApp.java src/com/fariqorganizer/util/*.java src/com/fariqorganizer/model/*.java src/com/fariqorganizer/dao/*.java src/com/fariqorganizer/view/*.java
if errorlevel 1 (
    echo Kompilasi gagal!
    pause
    exit /b 1
)
echo Menjalankan FariqOrganizer...
java -cp "build/classes;lib/*" com.fariqorganizer.MainApp
