package com.jared.todo.mapper;

import com.jared.todo.model.Group;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GroupMapper {
    int insert(Group group);
    int delete(Integer groupId);
    int update(Group group);
    Group findById(Integer groupId);
    List<Group> findAllByUserId(Integer userId);
}
