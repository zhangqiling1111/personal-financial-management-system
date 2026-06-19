@echo off
echo ====================================
echo 启动个人理财系统 - 前端服务
echo ====================================
echo.

cd frontend

echo 检查Node.js环境...
node -v
if %errorlevel% neq 0 (
    echo [错误] 未找到Node.js，请先安装Node.js 16+
    pause
    exit /b 1
)

echo.
echo 检查npm环境...
npm -v
if %errorlevel% neq 0 (
    echo [错误] 未找到npm
    pause
    exit /b 1
)

echo.
if not exist "node_modules" (
    echo 安装依赖包...
    call npm install
    if %errorlevel% neq 0 (
        echo [错误] 依赖安装失败
        pause
        exit /b 1
    )
)

echo.
echo 启动前端开发服务器...
echo 前端服务将在 http://localhost:3000 启动
echo.
call npm run dev

pause

