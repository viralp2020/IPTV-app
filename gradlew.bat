@rem
@rem Copyright 2007 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0 (the "License");
@rem you may not use this file except in compliance with the License.
@rem You may obtain a copy of the License at
@rem
@rem      https://www.apache.org/licenses/LICENSE-2.0
@rem
@rem Unless required by applicable law or agreed to in writing, software
@rem distributed under the License is distributed on an "AS IS" BASIS,
@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@rem See the License for the specific language governing permissions and
@rem limitations under the License.
@rem

@if "%DEBUG%"=="" @echo off
@rem ##########################################################################
@rem
@rem  Gradle startup script for Windows
@rem
@rem ##########################################################################

@rem Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@rem Find java
if defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if "%ERRORLEVEL%"=="0" goto init

echo.
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.
goto fail

:findJavaFromJavaHome
set JAVA_EXE=%JAVA_HOME%\bin\java.exe
if exist "%JAVA_EXE%" goto init

echo.
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.
goto fail

:init
@rem Get command-line arguments, handling Windows variants

if not "%OS%"=="Windows_NT" goto win9xME_args

:win9xME_args
@rem Slurp the command line arguments.
set CMD_LINE_ARGS=
set _SKIP=2

:win9xME_args_slurp
if "x%~1"=="x" goto execute

set CMD_LINE_ARGS=%*
goto execute

:execute
@rem Setup the command line

set WRAPPER_PROPERTIES=%APP_HOME%\gradle\wrapper\gradle-wrapper.properties
for /f "usebackq tokens=1* delims==" %%a in ("%WRAPPER_PROPERTIES%") do (
    if "%%a"=="distributionUrl" set DISTRIBUTION_URL=%%b
)

set GRADLE_USER_HOME=%USERPROFILE%\.gradle
if defined GRADLE_USER_HOME (
    set GRADLE_USER_HOME=%GRADLE_USER_HOME%
)

set GRADLE_DIST=%GRADLE_USER_HOME%\wrapper\dists
for %%v in (%DISTRIBUTION_URL%) do set GRADLE_VERSION=%%~nv
set GRADLE_VERSION=%GRADLE_VERSION:gradle-=%
set GRADLE_VERSION=%GRADLE_VERSION:-bin=%

set GRADLE_HOME=%GRADLE_DIST%\gradle-%GRADLE_VERSION%

@rem Download Gradle if not installed
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
    echo Downloading Gradle %GRADLE_VERSION%...
    if not exist "%GRADLE_DIST%" mkdir "%GRADLE_DIST%"
    powershell -Command "Invoke-WebRequest -Uri '%DISTRIBUTION_URL%' -OutFile '%GRADLE_DIST%\gradle-%GRADLE_VERSION%-bin.zip'"
    echo Installing Gradle %GRADLE_VERSION%...
    powershell -Command "Expand-Archive -Path '%GRADLE_DIST%\gradle-%GRADLE_VERSION%-bin.zip' -DestinationPath '%GRADLE_DIST%' -Force"
    del "%GRADLE_DIST%\gradle-%GRADLE_VERSION%-bin.zip"
)

@rem Run Gradle
"%GRADLE_HOME%\bin\gradle.bat" --project-dir "%APP_HOME%" %*

:end
@rem End local scope for the variables with windows NT shell
if "%ERRORLEVEL%"=="0" goto mainEnd

:fail
rem Set variable GRADLE_EXIT_CONSOLE if you need the _script_ return code instead of
rem the _cmd.exe /c_ return code.
if not "" == "%GRADLE_EXIT_CONSOLE%" exit 1
exit /b 1

:mainEnd
if "%OS%"=="Windows_NT" endlocal

:omega
