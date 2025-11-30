package com.jared.todo.controller;

import com.jared.todo.common.Response;
import com.jared.todo.model.Group;
import com.jared.todo.service.GroupService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
    private final GroupService groupService;
    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    public Response<Group> addGroup(@Valid @RequestBody Group group, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        group.setUserId(userId);
        int result = groupService.addGroup(group);
        if(result == 1) {
            return Response.success(group);
        } else {
            return Response.error("创建失败！");
        }
    }

    @DeleteMapping("/{groupId}")
    public Response<Group> deleteGroup(@PathVariable Integer groupId,  HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        Group group = groupService.getGroup(groupId);
        if (group == null || !group.getUserId().equals(userId)) {
            return Response.error("无权操作！");
        }
        int result = groupService.deleteGroup(groupId);
        if(result == 1) {
            return Response.success("删除成功！");
        } else {
            return Response.error("删除失败！");
        }
    }

    @PutMapping
    public Response<Group> updateGroup(@Valid @RequestBody Group group, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (!groupService.permissionVerification(group.getGroupId(), userId)) {
            return Response.error("无权操作此分组！");
        }
        group.setUserId(userId);
        int result = groupService.updateGroup(group);
        if(result == 1) {
            return Response.success(group);
        } else {
            return Response.error("修改失败！");
        }
    }

    @GetMapping
    public Response<List<Group>> getAllGroups(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        List<Group> groups = groupService.getAllGroups(userId);
        return Response.success(groups);
    }
}
