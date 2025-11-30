package com.jared.todo.controller;

import com.jared.todo.common.Response;
import com.jared.todo.model.*;
import com.jared.todo.service.TodoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping("/{id}")
    public Response<Todo> getById(@PathVariable Integer id, HttpServletRequest http) {
        Integer userId = (Integer) http.getAttribute("userId");
        Todo todo = todoService.getById(id);

        // 验证权限：只能查看自己的待办事项
        if (todo != null && !todo.getUserId().equals(userId)) {
            return Response.error("无权访问此待办事项！");
        }

        return Response.success(todo);
    }
    @GetMapping("/getByUser")
    public Response<List<Todo>> getAllByUser(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        return Response.success(todoService.getAllByUser(userId));
    }
    @GetMapping("/getByGroup/{groupId}")
    public Response<List<Todo>> getAllByGroup(@PathVariable Integer groupId, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        return Response.success(todoService.getAllByGroup(groupId, userId));
    }
    @GetMapping("/search")
    public Response<List<Todo>> search(@RequestParam String keywords, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        TodoSearchParams searchParams = new TodoSearchParams();
        searchParams.setKeywords(keywords);
        searchParams.setUserId(userId);
        return Response.success(todoService.search(searchParams));
    }
    @PutMapping
    public Response<Todo> update(@Valid @RequestBody TodoUpdateParams updateParams, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Response.error("请先登录！");
        }
        updateParams.setUserId(userId);
        int result = todoService.update(updateParams);
        if (result == 1) {
            return Response.success("修改成功！");
        } else if (result == -1) {
            return Response.error("无权操作！");
        } else {
            return Response.error("修改失败！");
        }
    }
    @PostMapping
    public Response<Todo> create(@Valid @RequestBody Todo todo, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null)  return Response.error("请先登录!");
        todo.setCreateTime(new Date());
        todo.setIsCompleted(false);
        todo.setUserId(userId);
        int result = todoService.insert(todo);
        if (result == 1) {
            return Response.success(todo);
        } else {
            return Response.error("添加失败!");
        }
    }
    @DeleteMapping("/{todoId}")
    public Response<Todo> delete(@PathVariable Integer todoId, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Response.error("请先登录！");
        }
        int result = todoService.delete(todoId, userId);
        if (result == 1) {
            return Response.success();
        } else if (result == -1) {
            return Response.error("无权操作！");
        } else {
            return Response.error("删除失败!");
        }
    }
}
