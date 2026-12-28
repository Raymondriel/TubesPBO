@echo off
rem Membuat ulang Kostopia.jar. Butuh JDK (perintah javac dan jar ada di PATH).
cd /d "%~dp0"
if exist build rmdir /s /q build
mkdir build
javac --release 8 -encoding UTF-8 -d build src\contracts\*.java src\dao\*.java src\exception\*.java src\model\*.java src\util\*.java src\view\*.java
if errorlevel 1 goto gagal
cd build
for %%j in (..\lib\*.jar) do jar xf "%%j"
if exist META-INF\*.SF del /q META-INF\*.SF
if exist META-INF\*.RSA del /q META-INF\*.RSA
if exist META-INF\*.DSA del /q META-INF\*.DSA
if exist META-INF\MANIFEST.MF del /q META-INF\MANIFEST.MF
if exist module-info.class del /q module-info.class
jar cfe ..\Kostopia.jar view.MainKostopia .
if errorlevel 1 goto gagal
cd ..
rmdir /s /q build
echo BERHASIL: Kostopia.jar sudah dibuat.
pause
exit /b 0
:gagal
echo GAGAL. Baca pesan error di atas.
pause
exit /b 1
