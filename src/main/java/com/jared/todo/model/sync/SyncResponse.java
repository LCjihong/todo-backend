package com.jared.todo.model.sync;

import com.jared.todo.model.Group;
import com.jared.todo.model.Todo;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 同步响应
 * <p>
 * 服务端处理同步请求后的响应，包含处理结果和服务端的变更
 * </p>
 */
@Data
public class SyncResponse {
    /**
     * 服务器当前时间
     * 客户端应保存此时间作为下次同步的 lastSyncTime
     */
    private Date serverTime;

    /**
     * Todo 变更的处理结果
     */
    private List<SyncResult> todoResults;

    /**
     * Group 变更的处理结果
     */
    private List<SyncResult> groupResults;

    /**
     * 服务端在 lastSyncTime 之后变更的 Todo 列表
     * 客户端需要将这些数据更新到本地
     */
    private List<Todo> serverTodoChanges;

    /**
     * 服务端在 lastSyncTime 之后变更的 Group 列表
     */
    private List<Group> serverGroupChanges;
}

