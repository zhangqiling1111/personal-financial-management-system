@echo off
echo ====================================
echo 重新编译后端（仅编译，不启动）
echo ====================================
echo.

cd backend

echo 检查Java环境...
java -version
if %errorlevel% neq 0 (
    echo [错误] 未找到Java环境，请先安装JDK 17+
    pause
    exit /b 1
)

echo.
echo 检查Maven环境...
mvn -version
if %errorlevel% neq 0 (
    echo [错误] 未找到Maven，请先安装Maven
    pause
    exit /b 1
)

echo.
echo 开始编译项目...
call mvn clean install -DskipTests

if %errorlevel% neq 0 (
    echo [错误] 项目编译失败
    pause
    exit /b 1
)

echo.
echo [成功] 项目编译完成！
echo 请手动启动后端服务或运行 start-backend.bat
echo.
pause
