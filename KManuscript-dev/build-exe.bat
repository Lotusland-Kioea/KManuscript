@echo off
chcp 65001 > nul
echo ==========================================
echo  KManuscript .exe 打包脚本
echo ==========================================
echo.

REM Step 1: Build fat JAR
echo [1/3] 正在编译并打包 JAR...
call mvn clean package -q -DskipTests
if errorlevel 1 (
    echo [ERROR] Maven 打包失败，请检查编译错误。
    pause
    exit /b 1
)
echo [1/3] JAR 打包完成。
echo.

REM Step 2: Check jpackage availability
echo [2/3] 检查 jpackage 工具...
jpackage --version > nul 2>&1
if errorlevel 1 (
    echo [ERROR] 未找到 jpackage 工具。请确保你安装的是 JDK 14 或更高版本。
    echo        当前 Java 版本：
    java -version
    pause
    exit /b 1
)
echo [2/3] jpackage 可用。
echo.

REM Step 3: Build app-image (no WiX required)
echo [3/3] 正在生成可直接运行的 .exe...
if exist output rmdir /s /q output
jpackage ^
  --name KManuscript ^
  --input target ^
  --main-jar kmanuscript-1.0.0.jar ^
  --main-class com.kmanuscript.Main ^
  --type app-image ^
  --win-console ^
  --dest output ^
  --java-options "-Dfile.encoding=UTF-8"

if errorlevel 1 (
    echo [ERROR] jpackage 打包失败。
    pause
    exit /b 1
)

REM Step 4: Copy user guide
echo [4/4] 复制使用说明...
if exist "..\使用说明.txt" (
    copy /y "..\使用说明.txt" "output\KManuscript\使用说明.txt" > nul
    echo [4/4] 使用说明已复制。
) else (
    echo [4/4] 未找到 使用说明.txt，跳过。
)

echo.
echo ==========================================
echo  打包完成！
echo  可执行文件位置：output\KManuscript\KManuscript.exe
echo  使用说明位置：output\KManuscript\使用说明.txt
echo  将此文件夹整个复制到任意 Windows 电脑，双击即可运行
echo ==========================================
pause
