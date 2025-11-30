package com.jared.todo.controller;

import com.jared.todo.common.Response;
import com.jared.todo.model.ChangePasswordParams;
import com.jared.todo.model.User;
import com.jared.todo.service.UserService;
import com.jared.todo.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    private Response<Map<String, Object>> getMapResponse(User user) {
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("email", user.getEmail());
        result.put("token", token);
        return Response.success(result);
    }

    @PostMapping("/login")
    public Response<Map<String, Object>> login(@Valid @RequestBody User loginUser) {
        User user = userService.findByEmail(loginUser.getEmail());
        if (user == null) {
            return Response.error("用户不存在！");
        }
        if (!passwordEncoder.matches(loginUser.getPassword(), user.getPassword())) {
            return Response.error("密码错误！");
        }

        // 生成JWT Token
        return getMapResponse(user);
    }

    @PostMapping("/register")
    public Response<Map<String, Object>> register(@Valid @RequestBody User user) {
        if (userService.findByEmail(user.getEmail()) != null) {
            return Response.error("邮箱已存在");
        }
        user.setPassword(user.getPassword());
        int result = userService.register(user);
        if (result == 1) {
            return getMapResponse(user);
        } else {
            return Response.error("注册失败！");
        }
    }
    @GetMapping("/me")
    public Response<User> getCurrentUser(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        User user = userService.findById(userId);
        user.setPassword(null); // 不返回密码
        return Response.success(user);
    }
    @PutMapping
    public Response<User> changePassword(@Valid @RequestBody ChangePasswordParams data, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        // 只能更改自己的密码，传了别人的也没用
        data.setId(userId);
        int result = userService.changePassword(data);
        if (result == 1) {
            return Response.success("更换密码成功");
        } else {
            return Response.error("更换密码失败！");
        }
    }
    @DeleteMapping
    public Response<User> deleteAccount(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        int result = userService.deleteAccount(userId);
        if (result == 1) {
            return Response.success();
        } else if (result == -1) {
            return Response.error("您的账户信息未清除，无法删除账户！");
        } else {
            return Response.error("删除失败!");
        }
    }
}
