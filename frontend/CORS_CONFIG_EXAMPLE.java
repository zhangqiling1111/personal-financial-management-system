package com.finance.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS跨域配置
 * 
 * 这个配置允许前端（http://localhost:3000）访问后端API
 * 在生产环境中，需要修改allowedOrigins为实际的前端域名
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                // 开发环境：允许localhost:3000访问
                .allowedOrigins("http://localhost:3000")
                // 生产环境：修改为实际的前端域名
                // .allowedOrigins("http://your-frontend-domain.com")
                
                // 允许的HTTP方法
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                
                // 允许的请求头
                .allowedHeaders("*")
                
                // 允许发送认证信息（如Cookie、Authorization头）
                .allowCredentials(true)
                
                // 预检请求的缓存时间（秒）
                .maxAge(3600);
    }
}
