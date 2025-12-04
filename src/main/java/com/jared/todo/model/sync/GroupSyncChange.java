package com.jared.todo.model.sync;

import com.jared.todo.model.Group;
import lombok.Data;

import java.util.Date;

/**
 * Group 同步变更项
 * <p>
 * 描述客户端对单个 Group 的变更操作
 * </p>
 */
@Data
public class GroupSyncChange {
    /**
     * 变更类型：CREATE, UPDATE, DELETE
     */
    private TodoSyncChange.ChangeType type;

    /**
     * 客户端生成的唯一标识（UUID）
     * 用于 CREATE 操作时的去重
     */
    private String syncId;

    /**
     * 服务端的 Group ID
     * UPDATE 和 DELETE 操作时必须提供
     */
    private Integer groupId;

    /**
     * 客户端执行此操作的时间
     */
    private Date clientUpdatedAt;

    /**
     * Group 数据
     * CREATE 和 UPDATE 操作时提供
     */
    private Group data;
}

