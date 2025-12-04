package com.jared.todo.service;

import com.jared.todo.mapper.GroupMapper;
import com.jared.todo.mapper.TodoMapper;
import com.jared.todo.model.Group;
import com.jared.todo.model.Todo;
import com.jared.todo.model.TodoSearchParams;
import com.jared.todo.model.TodoUpdateParams;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;

@Service
public class TodoService {
    private final TodoMapper todoMapper;
    private final GroupMapper groupMapper;

    public TodoService (TodoMapper todoMapper, GroupMapper groupMapper) {
        this.todoMapper = todoMapper;
        this.groupMapper = groupMapper;
    }

    /**
     * 创建新的待办事项
     * 自动设置 updatedAt 和 isDeleted 初始值
     */
    public Integer insert(Todo todo) {
        // 设置同步相关的初始值
        if (todo.getUpdatedAt() == null) {
            todo.setUpdatedAt(new Date());
        }
        if (todo.getIsDeleted() == null) {
            todo.setIsDeleted(false);
        }
        return todoMapper.insert(todo);
    }

    /**
     * 更新待办事项
     */
    public Integer update(TodoUpdateParams updateParams) {
        // 权限验证：检查该 todo 是否属于当前用户
        Todo existingTodo = todoMapper.findById(updateParams.getTodoId());
        if (existingTodo == null || existingTodo.getIsDeleted() == Boolean.TRUE) {
            return -1; // 记录不存在或已删除
        }
        if (!updateParams.getUserId().equals(existingTodo.getUserId())) {
            return -1; // 无权操作
        }
        return todoMapper.update(updateParams);
    }

    /**
     * 删除待办事项（软删除）
     */
    public Integer delete(Integer id, Integer userId) {
        Todo todo = todoMapper.findById(id);
        // 权限验证：检查该 todo 是否属于当前用户
        if (todo == null || todo.getIsDeleted() == Boolean.TRUE) {
            return -1; // 记录不存在或已删除
        }
        if (!userId.equals(todo.getUserId())) {
            return -1; // 无权操作
        }
        // 使用软删除
        return todoMapper.softDelete(id);
    }

    /**
     * 根据 ID 获取待办事项
     */
    public Todo getById(Integer todoId) {
        Todo todo = todoMapper.findById(todoId);
        // 已删除的不返回
        if (todo != null && todo.getIsDeleted() == Boolean.TRUE) {
            return null;
        }
        return todo;
    }

    /**
     * 获取用户的所有待办事项（不包含已删除的）
     */
    public List<Todo> getAllByUser(Integer userId) {
        return todoMapper.findAllByUser(userId);
    }

    /**
     * 获取分组下的所有待办事项
     */
    public List<Todo> getAllByGroup(Integer groupId, Integer userId) {
        Group group = groupMapper.findById(groupId);
        if (group == null || group.getIsDeleted() == Boolean.TRUE || !userId.equals(group.getUserId())) {
            return Collections.emptyList();
        }
        return todoMapper.findAllByGroup(groupId);
    }

    /**
     * 搜索待办事项
     */
    public List<Todo> search(TodoSearchParams searchParams) {
        return todoMapper.search(searchParams);
    }
}
