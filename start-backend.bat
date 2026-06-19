@echo off
echo ====================================
echo 启动个人理财系统 - 后端服务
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
echo 启动Spring Boot应用...
echo 注意：请确保MySQL和Redis服务已启动
echo.
call mvn spring-boot:run

pause

