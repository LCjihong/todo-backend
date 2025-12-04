package com.jared.todo.model.sync;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 同步请求
 * <p>
 * 客户端发起同步时的请求体，包含上次同步时间和本地的变更列表
 * </p>
 */
@Data
public class SyncRequest {
    /**
     * 上次同步时间
     * 服务端会返回此时间之后的所有变更
     * 首次同步时传 null 或很早的时间
     */
    private Date lastSyncTime;

    /**
     * Todo 的变更列表
     */
    private List<TodoSyncChange> todoChanges;

    /**
     * Group 的变更列表
     */
    private List<GroupSyncChange> groupChanges;
}

