@echo off
REM Custom J2ME build script using Java 1.6

echo Building J2ME application with Java 1.6...

REM Set paths
set JAVA16_HOME=C:\Program Files\Java\jdk1.6.0_45
set JAVAC=%JAVA16_HOME%\bin\javac.exe
set JAR=%JAVA16_HOME%\bin\jar.exe
set J2ME_LIBS=C:\Java_ME_platform_SDK_3.3\lib
set PREVERIFY=C:\Java_ME_platform_SDK_3.3\bin\preverify.exe

REM Create build directories
if not exist build\compiled mkdir build\compiled
if not exist build\preverified mkdir build\preverified
if not exist dist mkdir dist

REM Compile with Java 1.6
echo Compiling Java sources...
"%JAVAC%" -bootclasspath "%J2ME_LIBS%\cldc_1.1.jar;%J2ME_LIBS%\midp_2.0.jar" -cp "" -d build\compiled -source 1.3 -target 1.1 -g:none src\basketball\*.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    exit /b %errorlevel%
)

REM Preverify classes
echo Preverifying classes...
"%PREVERIFY%" -classpath "%J2ME_LIBS%\cldc_1.1.jar;%J2ME_LIBS%\midp_2.0.jar" -d build\preverified build\compiled

if %errorlevel% neq 0 (
    echo Preverification failed!
    exit /b %errorlevel%
)

REM Create JAR manifest
echo Creating manifest...
echo Manifest-Version: 1.0 > build\manifest.mf
echo MIDlet-Name: BasketBall >> build\manifest.mf
echo MIDlet-Version: 1.0.0 >> build\manifest.mf
echo MIDlet-Vendor: Vendor >> build\manifest.mf
echo MIDlet-1: BasketBall, , basketball.Midlet >> build\manifest.mf
echo MicroEdition-Configuration: CLDC-1.1 >> build\manifest.mf
echo MicroEdition-Profile: MIDP-2.0 >> build\manifest.mf
echo. >> build\manifest.mf

REM Create JAR
echo Creating JAR file...
"%JAR%" cvfm dist\BasketBall.jar build\manifest.mf -C build\preverified .

REM Create JAD file
echo Creating JAD file...
echo MIDlet-1: BasketBall, , basketball.Midlet > dist\BasketBall.jad
echo MIDlet-Name: BasketBall >> dist\BasketBall.jad
echo MIDlet-Vendor: Vendor >> dist\BasketBall.jad
echo MIDlet-Version: 1.0.0 >> dist\BasketBall.jad
echo MicroEdition-Configuration: CLDC-1.1 >> dist\BasketBall.jad
echo MicroEdition-Profile: MIDP-2.0 >> dist\BasketBall.jad
for %%f in (dist\BasketBall.jar) do echo MIDlet-Jar-Size: %%~zf >> dist\BasketBall.jad
echo MIDlet-Jar-URL: BasketBall.jar >> dist\BasketBall.jad

echo Build completed successfully!
echo JAR: dist\BasketBall.jar
echo JAD: dist\BasketBall.jad