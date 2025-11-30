package com.jared.todo.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改密码请求参数
 */
@Data
public class ChangePasswordParams {
    Integer id;

    /**
     * 旧密码
     */
    @NotBlank(message = "旧密码不能为空")
    String oldPassword;

    /**
     * 新密码
     * - 长度限制与 User.password 保持一致
     */
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 50, message = "新密码长度必须在6-50个字符之间")
    String newPassword;
}
