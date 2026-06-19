# Maven 安装指南

## 问题
运行 `mvn clean install` 时提示："无法将'mvn'项识别为 cmdlet、函数、脚本文件或可运行程序的名称"

## 解决方案

### 方法 1: 使用安装脚本（推荐）

1. 以管理员权限运行 PowerShell
2. 在项目目录执行：
```powershell
powershell -ExecutionPolicy Bypass -File install-maven.ps1
```
3. 安装完成后，重新启动 PowerShell
4. 验证安装：`mvn --version`

### 方法 2: 使用 Chocolatey 安装

1. 首先安装 Chocolatey（如果未安装）：
```powershell
Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
```

2. 安装 Maven：
```powershell
choco install maven -y
```

3. 重新启动 PowerShell
4. 验证安装：`mvn --version`

### 方法 3: 使用 Scoop 安装

1. 首先安装 Scoop（如果未安装）：
```powershell
Set-ExecutionPolicy RemoteSigned -Scope CurrentUser
irm get.scoop.sh | iex
```

2. 安装 Maven：
```powershell
scoop install maven
```

3. 验证安装：`mvn --version`

### 方法 4: 手动安装

1. **下载 Maven**
   - 访问：https://maven.apache.org/download.cgi
   - 下载：apache-maven-3.9.5-bin.zip（或最新版本）

2. **解压**
   - 解压到：`C:\Program Files\Apache\Maven`（或其他目录）

3. **配置环境变量**
   - 打开"系统属性" > "高级" > "环境变量"
   - 新建系统变量：
     - 变量名：`MAVEN_HOME`
     - 变量值：`C:\Program Files\Apache\Maven\apache-maven-3.9.5`
   - 编辑系统变量 `Path`，添加：
     - `%MAVEN_HOME%\bin`

4. **验证安装**
   - 重新打开 PowerShell
   - 运行：`mvn --version`

## 注意事项

1. **Java 版本**：您的项目需要 Java 17，但系统当前是 Java 8
   - 项目 pom.xml 中要求：`<java.version>17</java.version>`
   - 需要先升级 Java 到 17 版本

2. **环境变量刷新**
   - 修改环境变量后，需要重新启动 PowerShell 才能生效
   - 或者运行：
```powershell
$env:Path = [System.Environment]::GetEnvironmentVariable('Path','Machine') + ";" + [System.Environment]::GetEnvironmentVariable('Path','User')
```

## 验证 Maven 安装

安装完成后，运行：
```powershell
mvn --version
```

应该看到类似输出：
```
Apache Maven 3.9.5
Maven home: C:\Program Files\Apache\Maven\apache-maven-3.9.5
Java version: ...
```


