package com.jared.todo.service;

import com.jared.todo.mapper.GroupMapper;
import com.jared.todo.mapper.TodoMapper;
import com.jared.todo.model.Group;
import com.jared.todo.model.Todo;
import com.jared.todo.model.TodoSearchParams;
import com.jared.todo.model.TodoUpdateParams;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class TodoService {
    private final TodoMapper todoMapper;
    private final GroupMapper groupMapper;

    public TodoService (TodoMapper todoMapper, GroupMapper groupMapper) {
        this.todoMapper = todoMapper;
        this.groupMapper = groupMapper;
    }
    public Integer insert(Todo todo) {
        return todoMapper.insert(todo);
    }

    public Integer update(TodoUpdateParams updateParams) {
        // 权限验证：检查该 todo 是否属于当前用户
        Todo existingTodo = todoMapper.findById(updateParams.getTodoId());
        if (existingTodo == null || !updateParams.getUserId().equals(existingTodo.getUserId())) {
            return -1; // 无权操作或记录不存在
        }
        return todoMapper.update(updateParams);
    }

    public Integer delete(Integer id, Integer userId) {
        Todo todo = todoMapper.findById(id);
        // 权限验证：检查该 todo 是否属于当前用户
        if (todo == null || !userId.equals(todo.getUserId())) {
            return -1; // 无权操作或记录不存在
        }
        return todoMapper.deleteById(id);
    }
    public Todo getById(Integer todoId) {
        return todoMapper.findById(todoId);
    }
    public List<Todo> getAllByUser(Integer userId) {
        return todoMapper.findAllByUser(userId);
    }
    public List<Todo> getAllByGroup(Integer groupId, Integer userId) {
        Group group = groupMapper.findById(groupId);
        if (group == null || !userId.equals(group.getUserId())) {
            return Collections.emptyList();
        }
        return todoMapper.findAllByGroup(groupId);
    }
    public List<Todo> search(TodoSearchParams searchParams) {
        return todoMapper.search(searchParams);
    }
}
