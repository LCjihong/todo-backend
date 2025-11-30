package com.jared.todo.mapper;

import com.jared.todo.model.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper {
    User findById(Integer id);
    User findByEmail(String email);
    List<User> findAll();
    int update(User user);
    int insert(User user);
    int deleteById(Integer id);
}
