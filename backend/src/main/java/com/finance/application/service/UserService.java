package com.finance.application.service;

import com.finance.domain.model.User;
import com.finance.domain.repository.UserRepository;
import com.finance.infrastructure.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 用户服务
 */
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 用户注册
     */
    @Transactional
    public User register(String username, String password, String realName, String email, String phone) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setEmail(email);
        user.setPhone(phone);

        return userRepository.save(user);
    }

    /**
     * 用户登录
     */
    public String login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (!userOpt.isPresent() || !passwordEncoder.matches(password, userOpt.get().getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        User user = userOpt.get();
        return jwtUtil.generateToken(user.getUsername(), user.getId());
    }

    /**
     * 根据用户名获取用户
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 更新用户信息
     */
    @Transactional
    public User updateUser(Long userId, String realName, String email, String phone) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        user.setRealName(realName);
        user.setEmail(email);
        user.setPhone(phone);

        return userRepository.save(user);
    }
}

