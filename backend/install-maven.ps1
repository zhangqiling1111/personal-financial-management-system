# Maven 安装脚本
# 此脚本将自动下载并配置 Maven

Write-Host "开始安装 Maven..." -ForegroundColor Green

# Maven 版本
$mavenVersion = "3.9.5"
$mavenZip = "apache-maven-$mavenVersion-bin.zip"
$mavenUrl = "https://dlcdn.apache.org/maven/maven-3/$mavenVersion/binaries/$mavenZip"

# 安装目录
$installDir = "$env:ProgramFiles\Apache\Maven"
$tempDir = "$env:TEMP\maven-install"

# 创建临时目录
Write-Host "创建临时目录..." -ForegroundColor Yellow
if (-not (Test-Path $tempDir)) {
    New-Item -ItemType Directory -Path $tempDir -Force | Out-Null
}

# 检查是否已经安装
if (Test-Path $installDir) {
    Write-Host "检测到 Maven 已安装，是否要重新安装？(Y/N)" -ForegroundColor Yellow
    $response = Read-Host
    if ($response -ne "Y" -and $response -ne "y") {
        Write-Host "取消安装" -ForegroundColor Red
        exit 0
    }
    Remove-Item -Path $installDir -Recurse -Force
}

# 创建安装目录
Write-Host "创建安装目录: $installDir" -ForegroundColor Yellow
New-Item -ItemType Directory -Path $installDir -Force | Out-Null

# 下载 Maven
$zipPath = Join-Path $tempDir $mavenZip
Write-Host "正在下载 Maven $mavenVersion..." -ForegroundColor Yellow
Write-Host "下载地址: $mavenUrl" -ForegroundColor Gray

try {
    Invoke-WebRequest -Uri $mavenUrl -OutFile $zipPath -UseBasicParsing
    Write-Host "下载完成" -ForegroundColor Green
} catch {
    Write-Host "下载失败: $_" -ForegroundColor Red
    Write-Host "请检查网络连接或手动下载: $mavenUrl" -ForegroundColor Yellow
    exit 1
}

# 解压
Write-Host "正在解压..." -ForegroundColor Yellow
try {
    Expand-Archive -Path $zipPath -DestinationPath $installDir -Force
    Write-Host "解压完成" -ForegroundColor Green
} catch {
    Write-Host "解压失败: $_" -ForegroundColor Red
    exit 1
}

# 找到解压后的目录
$extractedDir = Get-ChildItem -Path $installDir -Directory | Where-Object { $_.Name -like "apache-maven-*" } | Select-Object -First 1
if ($extractedDir) {
    # 将内容移动到安装目录
    $mavenHome = $extractedDir.FullName
    Write-Host "Maven 已解压到: $mavenHome" -ForegroundColor Green
} else {
    Write-Host "找不到解压后的 Maven 目录" -ForegroundColor Red
    exit 1
}

# 配置环境变量
Write-Host "正在配置环境变量..." -ForegroundColor Yellow

$mavenBin = Join-Path $mavenHome "bin"

# 添加到用户 PATH
$userPath = [Environment]::GetEnvironmentVariable("Path", "User")
if ($userPath -notlike "*$mavenBin*") {
    [Environment]::SetEnvironmentVariable("Path", "$userPath;$mavenBin", "User")
    Write-Host "已将 $mavenBin 添加到用户 PATH" -ForegroundColor Green
} else {
    Write-Host "$mavenBin 已在 PATH 中" -ForegroundColor Green
}

# 设置 MAVEN_HOME
[Environment]::SetEnvironmentVariable("MAVEN_HOME", $mavenHome, "User")
Write-Host "已设置 MAVEN_HOME = $mavenHome" -ForegroundColor Green

# 清理临时文件
Write-Host "清理临时文件..." -ForegroundColor Yellow
Remove-Item -Path $tempDir -Recurse -Force -ErrorAction SilentlyContinue

Write-Host "`n安装完成！" -ForegroundColor Green
Write-Host "Maven 安装目录: $mavenHome" -ForegroundColor Cyan
Write-Host "`n请重新启动 PowerShell 或运行以下命令以刷新环境变量:" -ForegroundColor Yellow
Write-Host "`$env:Path = [System.Environment]::GetEnvironmentVariable('Path','Machine') + `";`" + [System.Environment]::GetEnvironmentVariable('Path','User')" -ForegroundColor Gray
Write-Host "`n然后运行 'mvn --version' 验证安装" -ForegroundColor Yellow


