@echo off
echo ====================================
echo 系统诊断工具
echo ====================================
echo.

echo [1/5] 检查Java环境...
java -version
if %errorlevel% neq 0 (
    echo [X] Java未找到
) else (
    echo [OK] Java已安装
)
echo.

echo [2/5] 检查Maven环境...
mvn -version
if %errorlevel% neq 0 (
    echo [X] Maven未找到
) else (
    echo [OK] Maven已安装
)
echo.

echo [3/5] 检查MySQL连接...
echo 尝试连接MySQL (localhost:3306)...
mysql -h localhost -u root -p111111 -e "SELECT 1" >nul 2>&1
if %errorlevel% neq 0 (
    echo [X] MySQL连接失败
    echo 请确保MySQL服务已启动，用户名为root，密码为111111
) else (
    echo [OK] MySQL连接成功
)
echo.

echo [4/5] 检查Redis连接...
echo 尝试连接Redis (localhost:6379)...
redis-cli ping >nul 2>&1
if %errorlevel% neq 0 (
    echo [X] Redis连接失败
    echo 请确保Redis服务已启动
) else (
    echo [OK] Redis连接成功
)
echo.

echo [5/5] 检查后端服务...
echo 尝试访问后端API (http://localhost:8080/api/categories/user/1)...
curl -s http://localhost:8080/api/categories/user/1 >nul 2>&1
if %errorlevel% neq 0 (
    echo [X] 后端服务未运行或无响应
    echo 请运行 start-backend.bat 启动后端
) else (
    echo [OK] 后端服务正常运行
)
echo.

echo ====================================
echo 诊断完成
echo ====================================
pause
