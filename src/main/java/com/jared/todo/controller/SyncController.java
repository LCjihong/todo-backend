package com.jared.todo.controller;

import com.jared.todo.common.Response;
import com.jared.todo.model.sync.SyncRequest;
import com.jared.todo.model.sync.SyncResponse;
import com.jared.todo.service.SyncService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

/**
 * 同步接口控制器
 * <p>
 * 提供离线同步功能的 API 接口，允许客户端在网络恢复后
 * 将本地变更同步到服务器，并获取服务器端的变更。
 * </p>
 *
 * <h3>使用流程：</h3>
 * <ol>
 *     <li>客户端在本地记录所有离线操作（使用 syncId 标识）</li>
 *     <li>网络恢复后，调用 /api/sync 接口</li>
 *     <li>传入 lastSyncTime 和本地的 changes 列表</li>
 *     <li>服务端处理变更，返回处理结果和服务端的变更</li>
 *     <li>客户端根据响应更新本地数据库和 lastSyncTime</li>
 * </ol>
 *
 * <h3>客户端优先策略：</h3>
 * <p>
 * 当同一数据在客户端和服务端都有修改时，以客户端的数据为准。
 * 这种策略适合个人 Todo 应用，因为用户的操作意图应该被优先尊重。
 * </p>
 */
@RestController
@RequestMapping("/api/sync")
public class SyncController {

    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    /**
     * 执行数据同步
     * <p>
     * 接收客户端的变更列表，处理后返回服务端的变更。
     * </p>
     *
     * <h4>请求示例：</h4>
     * <pre>
     * POST /api/sync
     * {
     *   "lastSyncTime": "2024-12-04T10:00:00.000Z",
     *   "todoChanges": [
     *     {
     *       "type": "CREATE",
     *       "syncId": "uuid-xxx-xxx",
     *       "data": { "title": "新任务", "description": "描述" }
     *     },
     *     {
     *       "type": "UPDATE",
     *       "todoId": 123,
     *       "data": { "title": "修改后的标题", "isCompleted": true }
     *     },
     *     {
     *       "type": "DELETE",
     *       "todoId": 456
     *     }
     *   ],
     *   "groupChanges": [...]
     * }
     * </pre>
     *
     * <h4>响应示例：</h4>
     * <pre>
     * {
     *   "code": 200,
     *   "success": true,
     *   "data": {
     *     "serverTime": "2024-12-04T12:00:00.000Z",
     *     "todoResults": [
     *       { "syncId": "uuid-xxx-xxx", "serverId": 789, "status": "SUCCESS" },
     *       { "serverId": 123, "status": "SUCCESS" },
     *       { "serverId": 456, "status": "SUCCESS" }
     *     ],
     *     "serverTodoChanges": [...],
     *     "serverGroupChanges": [...]
     *   }
     * }
     * </pre>
     *
     * @param request     同步请求
     * @param httpRequest HTTP 请求（用于获取用户 ID）
     * @return 同步响应
     */
    @PostMapping
    public Response<SyncResponse> sync(@RequestBody SyncRequest request, HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        if (userId == null) {
            return Response.error("请先登录！");
        }

        SyncResponse response = syncService.sync(userId, request);
        return Response.success(response);
    }
}

