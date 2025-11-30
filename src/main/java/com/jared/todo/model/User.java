package com.jared.todo.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户实体类
 * <p>
 * 使用 Jakarta Validation 注解对用户输入进行校验，
 * 配合 Controller 中的 @Valid 注解使用，可在请求到达业务逻辑前自动验证参数。
 * </p>
 */
@Data
public class User {
    private Integer id;

    /**
     * 用户邮箱
     * - @NotBlank: 不能为空或纯空白字符
     * - @Email: 必须符合邮箱格式
     * - @Size: 限制长度范围
     */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    /**
     * 用户密码
     * - @NotBlank: 不能为空
     * - @Size: 密码长度必须在 6-50 个字符之间
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 50, message = "密码长度必须在6-50个字符之间")
    private String password;
}
