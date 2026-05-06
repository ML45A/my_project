package com.movieticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movieticket.entity.User;
import com.movieticket.mapper.UserMapper;
import com.movieticket.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public Map<String, Object> login(String username, String password) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            return Map.of("success", false, "message", "用户名或密码错误");
        }

        String storedPassword = user.getPassword();
        boolean passwordMatch;

        if (storedPassword.startsWith("$2")) {
            passwordMatch = passwordEncoder.matches(password, storedPassword);
        } else {
            String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
            passwordMatch = encryptedPassword.equals(storedPassword);
            if (passwordMatch) {
                user.setPassword(passwordEncoder.encode(password));
                userMapper.updateById(user);
            }
        }

        if (!passwordMatch) {
            return Map.of("success", false, "message", "用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), user.getCinemaId());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("token", token);
        result.put("role", user.getRole());
        result.put("cinemaId", user.getCinemaId());
        return result;
    }
    
    public Map<String, Object> register(String username, String password, String role, Long cinemaId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User existUser = userMapper.selectOne(wrapper);
        
        if (existUser != null) {
            return Map.of("success", false, "message", "用户名已存在");
        }
        
        if (!"user".equals(role) && !"cinema".equals(role)) {
            return Map.of("success", false, "message", "无效的角色类型");
        }

        if ("cinema".equals(role) && cinemaId == null) {
            return Map.of("success", false, "message", "电影院用户必须选择所属影院");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setCinemaId(cinemaId);
        
        userMapper.insert(user);
        return Map.of("success", true);
    }
    
    public User getUserById(Long userId) {
        return userMapper.selectById(userId);
    }
}
