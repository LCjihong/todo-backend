package com.jared.todo.model.sync;

import com.jared.todo.model.Todo;
import lombok.Data;

import java.util.Date;

/**
 * Todo 同步变更项
 * <p>
 * 描述客户端对单个 Todo 的变更操作
 * </p>
 */
@Data
public class TodoSyncChange {
    /**
     * 变更类型：CREATE, UPDATE, DELETE
     */
    private ChangeType type;

    /**
     * 客户端生成的唯一标识（UUID）
     * 用于 CREATE 操作时的去重
     */
    private String syncId;

    /**
     * 服务端的 Todo ID
     * UPDATE 和 DELETE 操作时必须提供
     */
    private Integer todoId;

    /**
     * 客户端执行此操作的时间
     * 用于冲突检测（虽然客户端优先策略下不太需要）
     */
    private Date clientUpdatedAt;

    /**
     * Todo 数据
     * CREATE 和 UPDATE 操作时提供
     */
    private Todo data;

    /**
     * 变更类型枚举
     */
    public enum ChangeType {
        CREATE,  // 创建
        UPDATE,  // 更新
        DELETE   // 删除
    }
}

