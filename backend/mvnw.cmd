@echo off
@rem Licensed to the Apache Software Foundation (ASF) under one or more contributor license agreements.
@rem GENZ Maven Wrapper for Windows 11 (requires Java 21 JDK)

setlocal enabledelayedexpansion

set "SCRIPT_DIR=%~dp0"
if "%SCRIPT_DIR:~-1%"=="\" set "SCRIPT_DIR=%SCRIPT_DIR:~0,-1%"

if not defined JAVA_HOME (
    for /f "delims=" %%i in ('where java 2^>nul') do (
        set "JAVA_EXE=%%i"
        goto :found_java
    )
    echo ERROR: JAVA_HOME is not set and java.exe was not found in PATH.
    echo Please install JDK 21 and set JAVA_HOME.
    exit /b 1
) else (
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
)

:found_java
@rem If Maven is installed globally, use it directly
where mvn >nul 2>&1
if %ERRORLEVEL%==0 (
    mvn %*
    exit /b %ERRORLEVEL%
)

set "MAVEN_VERSION=3.9.9"
set "MAVEN_USER_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%"
set "MAVEN_HOME=%MAVEN_USER_HOME%\apache-maven-%MAVEN_VERSION%"
set "MAVEN_ZIP=%MAVEN_USER_HOME%\apache-maven-%MAVEN_VERSION%-bin.zip"
set "MAVEN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip"

if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Downloading Apache Maven %MAVEN_VERSION%...
    if not exist "%MAVEN_USER_HOME%" mkdir "%MAVEN_USER_HOME%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri '%MAVEN_URL%' -OutFile '%MAVEN_ZIP%'"
    if errorlevel 1 (
        echo ERROR: Failed to download Maven. Check internet connection or install Maven manually.
        exit /b 1
    )
    echo Extracting Apache Maven %MAVEN_VERSION%...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath '%MAVEN_USER_HOME%' -Force"
    del /q "%MAVEN_ZIP%" >nul 2>&1
)

call "%MAVEN_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
