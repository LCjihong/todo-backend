package com.jared.todo.mapper;

import com.jared.todo.model.Todo;
import com.jared.todo.model.TodoSearchParams;
import com.jared.todo.model.TodoUpdateParams;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TodoMapper {
    Todo findById(Integer id);
    List<Todo> findAllByUser(Integer userid);
    List<Todo> findAllByGroup(Integer groupId);
    List<Todo> search(TodoSearchParams searchParams);
    int update(TodoUpdateParams updateParams);
    int insert(Todo todo);
    int deleteById(Integer id);
}
