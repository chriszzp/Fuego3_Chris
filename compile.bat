@echo off
REM Script solo para compilar los archivos Java

echo Compilando Simulador de Fuego...
cd src
javac *.java

if errorlevel 1 (
    echo.
    echo ERROR: La compilacion fallo
    pause
    exit /b 1
) else (
    echo.
    echo Compilacion exitosa!
    echo Usa 'run.bat' para ejecutar el programa
    pause
)

