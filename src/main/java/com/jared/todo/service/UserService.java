package com.jared.todo.service;

import com.jared.todo.mapper.UserMapper;
import com.jared.todo.model.ChangePasswordParams;
import com.jared.todo.model.User;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public User findById(Integer id) {
        return userMapper.findById(id);
    }
    public User findByEmail(String email) {
        return userMapper.findByEmail(email);
    }
    public List<User> findAll() {
        return userMapper.findAll();
    }
    public int changePassword(ChangePasswordParams data) {
        User user = userMapper.findById(data.getId());
        if (user == null) {
            return 0; // 用户不存在
        }

        // 校验旧密码
        if (passwordEncoder.matches(data.getOldPassword(), user.getPassword())) {
            // 加密新密码并保存
            user.setPassword(passwordEncoder.encode(data.getNewPassword()));
            return userMapper.update(user);
        } else {
            return 0; // 旧密码不正确
        }
    }
    public int register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userMapper.insert(user);
    }
    public int deleteAccount(Integer id) {
        try {
            return userMapper.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            // 外键约束报错
            return -1;
        }
    }
}
