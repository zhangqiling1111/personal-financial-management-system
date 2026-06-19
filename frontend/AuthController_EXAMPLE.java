package com.finance.presentation.controller;

import com.finance.application.service.UserService;
import com.finance.domain.model.User;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器示例
 * 
 * 确保登录接口返回token和用户信息
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    // 注入JWT或其他token生成服务
    // private final JwtTokenProvider jwtTokenProvider;

    /**
     * 登录接口
     * 
     * 返回格式：
     * {
     *   "token": "eyJhbGciOiJIUzI1NiJ9...",
     *   "userId": 1,
     *   "username": "admin1",
     *   "realName": "管理员",
     *   "email": "admin@example.com"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // 验证用户名和密码
            User user = userService.authenticate(request.getUsername(), request.getPassword());
            
            if (user == null) {
                return ResponseEntity.badRequest().body("用户名或密码错误");
            }
            
            // 生成token
            String token = generateToken(user);
            // String token = jwtTokenProvider.generateToken(user.getUsername());
            
            // 返回登录响应
            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
            response.setRealName(user.getRealName());
            response.setEmail(user.getEmail());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 注册接口
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User user = userService.register(
                    request.getUsername(),
                    request.getPassword(),
                    request.getRealName(),
                    request.getEmail(),
                    request.getPhone()
            );
            
            return ResponseEntity.ok(new RegisterResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getRealName()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 生成token的示例方法
     * 实际应该使用JWT或其他安全的token生成方式
     */
    private String generateToken(User user) {
        // 这是一个示例实现
        // 实际应该使用JWT库，如：
        // return Jwts.builder()
        //     .setSubject(user.getUsername())
        //     .setIssuedAt(new Date())
        //     .setExpiration(new Date(System.currentTimeMillis() + 86400000)) // 24小时
        //     .signWith(SignatureAlgorithm.HS512, "your-secret-key")
        //     .compact();
        
        return "token_" + user.getId() + "_" + System.currentTimeMillis();
    }

    @Data
    static class LoginRequest {
        private String username;
        private String password;
    }

    @Data
    static class LoginResponse {
        private String token;
        private Long userId;
        private String username;
        private String realName;
        private String email;
    }

    @Data
    static class RegisterRequest {
        private String username;
        private String password;
        private String realName;
        private String email;
        private String phone;
    }

    @Data
    static class RegisterResponse {
        private Long userId;
        private String username;
        private String realName;

        public RegisterResponse(Long userId, String username, String realName) {
            this.userId = userId;
            this.username = username;
            this.realName = realName;
        }
    }
}
