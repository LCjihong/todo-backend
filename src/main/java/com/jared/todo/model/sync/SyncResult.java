package com.jared.todo.model.sync;

import lombok.Data;

/**
 * 单个同步操作的处理结果
 */
@Data
public class SyncResult {
    /**
     * 客户端传来的 syncId（用于 CREATE 操作的结果匹配）
     */
    private String syncId;

    /**
     * 服务端分配的 ID
     * CREATE 成功后返回，客户端需要更新本地记录的 ID
     */
    private Integer serverId;

    /**
     * 处理状态
     */
    private Status status;

    /**
     * 错误信息（失败时）
     */
    private String message;

    /**
     * 处理状态枚举
     */
    public enum Status {
        SUCCESS,    // 成功
        DUPLICATE,  // 重复（CREATE 时 syncId 已存在，返回已有记录的 ID）
        NOT_FOUND,  // 记录不存在
        FAILED      // 其他失败
    }

    // ==================== 静态工厂方法 ====================

    public static SyncResult success(String syncId, Integer serverId) {
        SyncResult result = new SyncResult();
        result.setSyncId(syncId);
        result.setServerId(serverId);
        result.setStatus(Status.SUCCESS);
        return result;
    }

    public static SyncResult duplicate(String syncId, Integer existingId) {
        SyncResult result = new SyncResult();
        result.setSyncId(syncId);
        result.setServerId(existingId);
        result.setStatus(Status.DUPLICATE);
        result.setMessage("记录已存在");
        return result;
    }

    public static SyncResult notFound(String syncId, Integer serverId) {
        SyncResult result = new SyncResult();
        result.setSyncId(syncId);
        result.setServerId(serverId);
        result.setStatus(Status.NOT_FOUND);
        result.setMessage("记录不存在");
        return result;
    }

    public static SyncResult failed(String syncId, String message) {
        SyncResult result = new SyncResult();
        result.setSyncId(syncId);
        result.setStatus(Status.FAILED);
        result.setMessage(message);
        return result;
    }
}

