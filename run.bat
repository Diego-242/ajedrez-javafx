@echo off
setlocal
pushd "%~dp0" || exit /b 1

if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" goto :ejecutar
    set "JAVA_HOME="
)

for /d %%D in ("%USERPROFILE%\.jdks\*") do (
    if exist "%%D\bin\javac.exe" set "JAVA_HOME=%%D"
)
for /d %%D in ("C:\Program Files\Java\jdk*") do (
    if exist "%%D\bin\javac.exe" set "JAVA_HOME=%%D"
)
for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk*") do (
    if exist "%%D\bin\javac.exe" set "JAVA_HOME=%%D"
)

if not defined JAVA_HOME (
    echo No se encontro un JDK 17 o superior.
    echo Instala un JDK o define JAVA_HOME antes de ejecutar este archivo.
    pause
    popd
    exit /b 1
)

:ejecutar
set "PATH=%JAVA_HOME%\bin;%PATH%"
call "%~dp0mvnw.cmd" javafx:run
set "resultado=%ERRORLEVEL%"
pause
popd
exit /b %resultado%
