package com.jared.todo.mapper;

import com.jared.todo.model.Todo;
import com.jared.todo.model.TodoSearchParams;
import com.jared.todo.model.TodoUpdateParams;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface TodoMapper {
    /**
     * 根据 ID 查询（包含已删除的）
     */
    Todo findById(Integer id);

    /**
     * 根据 syncId 查询（用于同步时去重）
     */
    Todo findBySyncId(@Param("syncId") String syncId, @Param("userId") Integer userId);

    /**
     * 查询用户的所有未删除记录
     */
    List<Todo> findAllByUser(Integer userid);

    /**
     * 查询分组下的所有未删除记录
     */
    List<Todo> findAllByGroup(Integer groupId);

    /**
     * 搜索（仅搜索未删除的）
     */
    List<Todo> search(TodoSearchParams searchParams);

    /**
     * 更新记录
     */
    int update(TodoUpdateParams updateParams);

    /**
     * 插入新记录
     */
    int insert(Todo todo);

    /**
     * 软删除
     */
    int softDelete(Integer id);

    /**
     * 硬删除（一般不用）
     */
    int deleteById(Integer id);

    /**
     * 同步用：查询指定时间之后更新的记录（包含已删除的）
     */
    List<Todo> findChangedAfter(@Param("userId") Integer userId, @Param("lastSyncTime") Date lastSyncTime);

    /**
     * 同步用：更新记录（客户端优先策略）
     */
    int syncUpdate(Todo todo);
}
