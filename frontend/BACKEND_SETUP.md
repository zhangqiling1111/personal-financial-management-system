# 后端服务启动指南

## 前端-后端连接配置

### 开发环境

前端已配置代理，指向后端服务：
- **前端地址**: `http://localhost:3000`
- **后端地址**: `http://localhost:8080`
- **API代理**: `/api` → `http://localhost:8080`

### 后端启动步骤

1. **确保后端Spring Boot应用配置正确**
   ```properties
   # application.properties 或 application.yml
   server.port=8080
   ```

2. **启动后端服务**
   ```bash
   # 使用Maven
   mvn spring-boot:run
   
   # 或使用Gradle
   gradle bootRun
   
   # 或直接运行JAR文件
   java -jar your-app.jar
   ```

3. **验证后端是否启动成功**
   - 打开浏览器访问: `http://localhost:8080/loans/user/1`
   - 如果能看到JSON响应（即使是错误信息），说明后端已启动

### 前端启动步骤

1. **安装依赖**
   ```bash
   npm install
   ```

2. **启动开发服务器**
   ```bash
   npm run dev
   ```

3. **打开浏览器**
   - 访问: `http://localhost:3000`

## 常见问题排查

### 问题1: "无法连接到服务器"
- ✓ 检查后端是否在 `http://localhost:8080` 运行
- ✓ 检查防火墙是否阻止了8080端口
- ✓ 查看浏览器控制台（F12）的Network标签，看请求是否发出

### 问题2: CORS错误
如果看到 CORS 相关错误，需要在后端添加CORS配置：

```java
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
```

### 问题3: 401未授权
- ✓ 确保已登录（localStorage中有token）
- ✓ 检查token是否过期
- ✓ 查看后端的认证配置

## 调试技巧

### 1. 查看浏览器控制台
按 `F12` 打开开发者工具，查看：
- **Console** 标签：查看错误信息
- **Network** 标签：查看API请求和响应

### 2. 查看后端日志
启动后端时，查看控制台输出，确认：
- 应用成功启动
- 监听端口8080
- 没有异常错误

### 3. 测试API连接
使用 curl 或 Postman 测试后端API：
```bash
curl -X GET http://localhost:8080/loans/user/1 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## 生产环境配置

如果需要部署到生产环境，需要修改：

1. **前端 vite.config.js**
   ```javascript
   server: {
     proxy: {
       '/api': {
         target: 'http://your-backend-domain.com',
         changeOrigin: true
       }
     }
   }
   ```

2. **后端CORS配置**
   ```java
   .allowedOrigins("http://your-frontend-domain.com")
   ```
