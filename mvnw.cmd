@ECHO OFF
SETLOCAL

REM ----------------------------------------------------------------------------
REM Apache Maven Wrapper startup script (adapted)
REM ----------------------------------------------------------------------------

SET "BASE_DIR=%~dp0"
IF "%BASE_DIR%"=="" SET "BASE_DIR=."

SET "WRAPPER_PROPS=%BASE_DIR%.mvn\wrapper\maven-wrapper.properties"
SET "WRAPPER_JAR=%BASE_DIR%.mvn\wrapper\maven-wrapper.jar"

IF NOT EXIST "%WRAPPER_PROPS%" (
  ECHO [mvnw] Cannot find %WRAPPER_PROPS%
  EXIT /B 1
)

SET "WRAPPER_URL="
SET "DIST_URL="
FOR /F "usebackq tokens=1,* delims==" %%A IN ("%WRAPPER_PROPS%") DO (
  IF /I "%%A"=="wrapperUrl" SET "WRAPPER_URL=%%B"
  IF /I "%%A"=="distributionUrl" SET "DIST_URL=%%B"
)

IF "%WRAPPER_URL%"=="" (
  ECHO [mvnw] wrapperUrl not defined in properties file
  EXIT /B 1
)
IF "%DIST_URL%"=="" (
  ECHO [mvnw] distributionUrl not defined in properties file
  EXIT /B 1
)

IF NOT EXIST "%WRAPPER_JAR%" (
  ECHO [mvnw] Wrapper JAR missing. Downloading from %WRAPPER_URL% ...
  POWERSHELL -NoLogo -NoProfile -Command "[Net.ServicePointManager]::SecurityProtocol='Tls12';(New-Object Net.WebClient).DownloadFile('%WRAPPER_URL%', '%WRAPPER_JAR%')" || (
    ECHO [mvnw] Failed to download wrapper jar
    EXIT /B 1
  )
)

WHERE java >NUL 2>&1
IF ERRORLEVEL 1 (
  ECHO [mvnw] Java executable not found on PATH. Install JDK 21+.
  EXIT /B 1
)

SET "MAVEN_PROJECTBASEDIR=%BASE_DIR%"
IF "%MAVEN_PROJECTBASEDIR:~-1%"=="\" SET "MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%"
SET "MULTIMODULE_PROP=-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%"
SET "JAVA_CMD=java "%MULTIMODULE_PROP%" -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain"
ECHO [mvnw] JAVA INVOCATION: %JAVA_CMD% %*


java "%MULTIMODULE_PROP%" -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
SET "EXIT_CODE=%ERRORLEVEL%"
ENDLOCAL & EXIT /B %EXIT_CODE%
