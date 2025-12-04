package com.jared.todo.service;

import com.jared.todo.mapper.GroupMapper;
import com.jared.todo.model.Group;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroupService {
    private final GroupMapper groupMapper;

    public GroupService(GroupMapper groupMapper) {
        this.groupMapper = groupMapper;
    }

    /**
     * 创建新分组
     */
    public Integer addGroup(Group group) {
        return groupMapper.insert(group);
    }

    /**
     * 更新分组
     */
    public Integer updateGroup(Group group) {
        return groupMapper.update(group);
    }

    /**
     * 删除分组（软删除）
     */
    public Integer deleteGroup(Integer id) {
        return groupMapper.softDelete(id);
    }

    /**
     * 根据 ID 获取分组
     */
    public Group getGroup(Integer id) {
        Group group = groupMapper.findById(id);
        // 已删除的不返回
        if (group != null && group.getIsDeleted() == Boolean.TRUE) {
            return null;
        }
        return group;
    }

    /**
     * 获取用户的所有分组（不包含已删除的）
     */
    public List<Group> getAllGroups(Integer id) {
        return groupMapper.findAllByUserId(id);
    }

    /**
     * 权限验证
     */
    public Boolean permissionVerification(Integer groupId, Integer userId) {
        Group group = groupMapper.findById(groupId);
        if (group != null && group.getIsDeleted() != Boolean.TRUE) {
            return userId.equals(group.getUserId());
        }
        return false;
    }
}
