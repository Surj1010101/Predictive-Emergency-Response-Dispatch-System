@ECHO OFF
setlocal

REM Maven Wrapper Windows script
set MAVEN_WRAPPER_DISABLE=%MAVEN_WRAPPER_DISABLE%
if "%MAVEN_WRAPPER_DISABLE%"=="1" (
  echo Maven Wrapper disabled.
  mvn %*
  exit /b %ERRORLEVEL%
)

set SCRIPT_DIR=%~dp0
set WRAPPER_JAR="%SCRIPT_DIR%.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_PROPERTIES="%SCRIPT_DIR%.mvn\wrapper\maven-wrapper.properties"

if not exist %WRAPPER_JAR% (
  echo Wrapper jar not found. Downloading...
  for /f "usebackq tokens=*" %%i in (%WRAPPER_PROPERTIES%) do (
    echo %%i | findstr /b /c:"wrapperUrl=" >nul && set WURL=%%i
  )
  set WURL=%WURL:wrapperUrl=%
  powershell -Command "[Net.ServicePointManager]::SecurityProtocol='Tls12'; (New-Object Net.WebClient).DownloadFile('%WURL%', '%WRAPPER_JAR:="=%')"
)

set JAVA_EXE=java.exe
where %JAVA_EXE% >nul 2>&1
if errorlevel 1 (
  echo Java not found on PATH. Please install JDK 21+.
  exit /b 1
)

set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

%JAVA_EXE% -cp %WRAPPER_JAR% %WRAPPER_LAUNCHER% %*

endlocal

