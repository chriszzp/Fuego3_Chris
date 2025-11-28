@echo off
pause
echo Programa finalizado
echo.

)
    exit /b 1
    pause
    echo ERROR: Error durante la ejecucion
    echo.
if errorlevel 1 (

java Main

echo.
echo [2/2] Ejecutando simulador...
echo.
echo [OK] Compilacion exitosa

)
    exit /b 1
    pause
    echo Revisa los errores anteriores
    echo ERROR: La compilacion fallo
    echo.
if errorlevel 1 (

javac *.java
echo [1/2] Compilando archivos Java...

cd src

echo.
echo ========================================
echo  Demoscene Effect - Java Implementation
echo  Simulador de Fuego Dinamico
echo ========================================

REM GSDAM 25-26 - Servicios y Procesos
REM Script de compilación y ejecución del Simulador de Fuego

