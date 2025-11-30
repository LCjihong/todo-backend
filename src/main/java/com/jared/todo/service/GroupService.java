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

    public Integer addGroup(Group group) {
        return groupMapper.insert(group);
    }

    public Integer updateGroup(Group group) {
        return groupMapper.update(group);
    }

    public Integer deleteGroup(Integer id) {
        return groupMapper.delete(id);
    }

    public Group getGroup(Integer id) {
        return groupMapper.findById(id);
    }

    public List<Group> getAllGroups(Integer id) {
        return groupMapper.findAllByUserId(id);
    }

    public Boolean permissionVerification(Integer groupId, Integer userId) {
        Group group = groupMapper.findById(groupId);
        if (group != null) {
            return userId.equals(group.getUserId());
        }
        return false;
    }
}
