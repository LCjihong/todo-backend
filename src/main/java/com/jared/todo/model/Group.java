package com.jared.todo.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 待办事项分组实体类
 */
@Data
public class Group {
    private Integer groupId;

    /**
     * 分组名称
     * - @NotBlank: 不能为空
     * - @Size: 限制长度
     */
    @NotBlank(message = "分组名称不能为空")
    @Size(max = 50, message = "分组名称长度不能超过50个字符")
    private String groupName;

    private Integer userId;
}
