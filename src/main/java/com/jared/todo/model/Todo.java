package com.jared.todo.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Date;

/**
 * 待办事项实体类
 * <p>
 * 对用户输入的待办事项内容进行校验，确保标题不为空且长度合理。
 * </p>
 */
@Data
public class Todo {
    private Integer todoId;

    /**
     * 待办事项标题
     * - @NotBlank: 标题不能为空
     * - @Size: 标题长度限制
     */
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    /**
     * 待办事项描述（可选）
     */
    @Size(max = 2000, message = "描述长度不能超过2000个字符")
    private String description;

    private Boolean isCompleted;
    private Integer groupId;
    private Integer userId;
    private Date createTime;
}
