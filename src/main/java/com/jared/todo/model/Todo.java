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
     * 客户端生成的唯一标识（UUID）
     * 用于离线创建时的去重，确保同一条数据不会被重复创建
     */
    @Size(max = 36, message = "syncId长度不能超过36个字符")
    private String syncId;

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

    /**
     * 最后更新时间
     * 用于同步时的冲突检测
     */
    private Date updatedAt;

    /**
     * 软删除标记
     * true 表示已删除，查询时默认过滤
     */
    private Boolean isDeleted;
}
