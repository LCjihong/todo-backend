package com.jared.todo.service;

import com.jared.todo.mapper.GroupMapper;
import com.jared.todo.mapper.TodoMapper;
import com.jared.todo.model.Group;
import com.jared.todo.model.Todo;
import com.jared.todo.model.sync.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 同步服务
 * <p>
 * 实现离线同步的核心逻辑，采用"客户端优先"策略：
 * 当客户端和服务端数据发生冲突时，以客户端数据为准。
 * </p>
 *
 * <h3>同步流程：</h3>
 * <ol>
 *     <li>接收客户端的变更列表和上次同步时间</li>
 *     <li>处理每个客户端变更（CREATE/UPDATE/DELETE）</li>
 *     <li>查询服务端在 lastSyncTime 之后的变更</li>
 *     <li>返回处理结果和服务端变更给客户端</li>
 * </ol>
 */
@Service
public class SyncService {

    private static final Logger logger = LoggerFactory.getLogger(SyncService.class);

    private final TodoMapper todoMapper;
    private final GroupMapper groupMapper;

    public SyncService(TodoMapper todoMapper, GroupMapper groupMapper) {
        this.todoMapper = todoMapper;
        this.groupMapper = groupMapper;
    }

    /**
     * 执行同步
     *
     * @param userId  当前用户 ID
     * @param request 同步请求
     * @return 同步响应
     */
    @Transactional
    public SyncResponse sync(Integer userId, SyncRequest request) {
        SyncResponse response = new SyncResponse();
        response.setServerTime(new Date());

        // 1. 处理 Group 变更（Group 要先处理，因为 Todo 可能依赖 Group）
        List<SyncResult> groupResults = new ArrayList<>();
        if (request.getGroupChanges() != null) {
            for (GroupSyncChange change : request.getGroupChanges()) {
                SyncResult result = processGroupChange(userId, change);
                groupResults.add(result);
            }
        }
        response.setGroupResults(groupResults);

        // 2. 处理 Todo 变更
        List<SyncResult> todoResults = new ArrayList<>();
        if (request.getTodoChanges() != null) {
            for (TodoSyncChange change : request.getTodoChanges()) {
                SyncResult result = processTodoChange(userId, change);
                todoResults.add(result);
            }
        }
        response.setTodoResults(todoResults);

        // 3. 查询服务端在 lastSyncTime 之后的变更
        Date lastSyncTime = request.getLastSyncTime();
        if (lastSyncTime == null) {
            // 首次同步，返回所有数据
            lastSyncTime = new Date(0);
        }

        // 查询服务端的 Todo 变更
        List<Todo> serverTodoChanges = todoMapper.findChangedAfter(userId, lastSyncTime);
        response.setServerTodoChanges(serverTodoChanges);

        // 查询服务端的 Group 变更
        List<Group> serverGroupChanges = groupMapper.findChangedAfter(userId, lastSyncTime);
        response.setServerGroupChanges(serverGroupChanges);

        logger.info("用户 {} 同步完成: Todo变更 {} 条, Group变更 {} 条, 服务端Todo {} 条, 服务端Group {} 条",
                userId,
                todoResults.size(),
                groupResults.size(),
                serverTodoChanges.size(),
                serverGroupChanges.size());

        return response;
    }

    /**
     * 处理单个 Todo 变更
     * <p>
     * 客户端优先策略：无论服务端数据如何，都以客户端数据为准
     * </p>
     */
    private SyncResult processTodoChange(Integer userId, TodoSyncChange change) {
        try {
            switch (change.getType()) {
                case CREATE:
                    return handleTodoCreate(userId, change);
                case UPDATE:
                    return handleTodoUpdate(userId, change);
                case DELETE:
                    return handleTodoDelete(userId, change);
                default:
                    return SyncResult.failed(change.getSyncId(), "未知的变更类型");
            }
        } catch (Exception e) {
            logger.error("处理 Todo 变更失败: {}", e.getMessage(), e);
            return SyncResult.failed(change.getSyncId(), "处理失败: " + e.getMessage());
        }
    }

    /**
     * 处理 Todo 创建
     */
    private SyncResult handleTodoCreate(Integer userId, TodoSyncChange change) {
        String syncId = change.getSyncId();

        // 检查是否已存在（去重）
        if (syncId != null) {
            Todo existing = todoMapper.findBySyncId(syncId, userId);
            if (existing != null) {
                // 已存在，返回已有记录的 ID（幂等性）
                logger.debug("Todo syncId={} 已存在，返回已有记录 todoId={}", syncId, existing.getTodoId());
                return SyncResult.duplicate(syncId, existing.getTodoId());
            }
        }

        // 创建新记录
        Todo todo = change.getData();
        todo.setSyncId(syncId);
        todo.setUserId(userId);
        todo.setUpdatedAt(new Date());
        if (todo.getCreateTime() == null) {
            todo.setCreateTime(new Date());
        }
        if (todo.getIsCompleted() == null) {
            todo.setIsCompleted(false);
        }
        if (todo.getIsDeleted() == null) {
            todo.setIsDeleted(false);
        }

        todoMapper.insert(todo);
        logger.debug("创建 Todo: syncId={}, todoId={}", syncId, todo.getTodoId());
        return SyncResult.success(syncId, todo.getTodoId());
    }

    /**
     * 处理 Todo 更新
     * <p>
     * 客户端优先：直接覆盖服务端数据
     * </p>
     */
    private SyncResult handleTodoUpdate(Integer userId, TodoSyncChange change) {
        Integer todoId = change.getTodoId();

        // 检查记录是否存在且属于当前用户
        Todo existing = todoMapper.findById(todoId);
        if (existing == null || !userId.equals(existing.getUserId())) {
            return SyncResult.notFound(change.getSyncId(), todoId);
        }

        // 客户端优先：直接更新
        Todo todo = change.getData();
        todo.setTodoId(todoId);
        todo.setUserId(userId);
        todoMapper.syncUpdate(todo);

        logger.debug("更新 Todo: todoId={}", todoId);
        return SyncResult.success(change.getSyncId(), todoId);
    }

    /**
     * 处理 Todo 删除
     * <p>
     * 使用软删除，设置 isDeleted=true
     * </p>
     */
    private SyncResult handleTodoDelete(Integer userId, TodoSyncChange change) {
        Integer todoId = change.getTodoId();

        // 检查记录是否存在且属于当前用户
        Todo existing = todoMapper.findById(todoId);
        if (existing == null || !userId.equals(existing.getUserId())) {
            return SyncResult.notFound(change.getSyncId(), todoId);
        }

        // 软删除
        todoMapper.softDelete(todoId);
        logger.debug("删除 Todo: todoId={}", todoId);
        return SyncResult.success(change.getSyncId(), todoId);
    }

    /**
     * 处理单个 Group 变更
     */
    private SyncResult processGroupChange(Integer userId, GroupSyncChange change) {
        try {
            switch (change.getType()) {
                case CREATE:
                    return handleGroupCreate(userId, change);
                case UPDATE:
                    return handleGroupUpdate(userId, change);
                case DELETE:
                    return handleGroupDelete(userId, change);
                default:
                    return SyncResult.failed(change.getSyncId(), "未知的变更类型");
            }
        } catch (Exception e) {
            logger.error("处理 Group 变更失败: {}", e.getMessage(), e);
            return SyncResult.failed(change.getSyncId(), "处理失败: " + e.getMessage());
        }
    }

    /**
     * 处理 Group 创建
     */
    private SyncResult handleGroupCreate(Integer userId, GroupSyncChange change) {
        String syncId = change.getSyncId();

        // 检查是否已存在（去重）
        if (syncId != null) {
            Group existing = groupMapper.findBySyncId(syncId, userId);
            if (existing != null) {
                logger.debug("Group syncId={} 已存在，返回已有记录 groupId={}", syncId, existing.getGroupId());
                return SyncResult.duplicate(syncId, existing.getGroupId());
            }
        }

        // 创建新记录
        Group group = change.getData();
        group.setSyncId(syncId);
        group.setUserId(userId);

        groupMapper.insert(group);
        logger.debug("创建 Group: syncId={}, groupId={}", syncId, group.getGroupId());
        return SyncResult.success(syncId, group.getGroupId());
    }

    /**
     * 处理 Group 更新
     */
    private SyncResult handleGroupUpdate(Integer userId, GroupSyncChange change) {
        Integer groupId = change.getGroupId();

        // 检查记录是否存在且属于当前用户
        Group existing = groupMapper.findById(groupId);
        if (existing == null || !userId.equals(existing.getUserId())) {
            return SyncResult.notFound(change.getSyncId(), groupId);
        }

        // 客户端优先：直接更新
        Group group = change.getData();
        group.setGroupId(groupId);
        group.setUserId(userId);
        groupMapper.syncUpdate(group);

        logger.debug("更新 Group: groupId={}", groupId);
        return SyncResult.success(change.getSyncId(), groupId);
    }

    /**
     * 处理 Group 删除
     */
    private SyncResult handleGroupDelete(Integer userId, GroupSyncChange change) {
        Integer groupId = change.getGroupId();

        // 检查记录是否存在且属于当前用户
        Group existing = groupMapper.findById(groupId);
        if (existing == null || !userId.equals(existing.getUserId())) {
            return SyncResult.notFound(change.getSyncId(), groupId);
        }

        // 软删除
        groupMapper.softDelete(groupId);
        logger.debug("删除 Group: groupId={}", groupId);
        return SyncResult.success(change.getSyncId(), groupId);
    }
}

