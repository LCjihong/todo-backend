package com.jared.todo.mapper;

import com.jared.todo.model.Group;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface GroupMapper {
    /**
     * 插入新分组
     */
    int insert(Group group);

    /**
     * 硬删除
     */
    int delete(Integer groupId);

    /**
     * 软删除
     */
    int softDelete(Integer groupId);

    /**
     * 更新分组
     */
    int update(Group group);

    /**
     * 根据 ID 查询（包含已删除的）
     */
    Group findById(Integer groupId);

    /**
     * 根据 syncId 查询（用于同步时去重）
     */
    Group findBySyncId(@Param("syncId") String syncId, @Param("userId") Integer userId);

    /**
     * 查询用户的所有未删除分组
     */
    List<Group> findAllByUserId(Integer userId);

    /**
     * 同步用：查询指定时间之后更新的记录
     */
    List<Group> findChangedAfter(@Param("userId") Integer userId, @Param("lastSyncTime") Date lastSyncTime);

    /**
     * 同步用：更新
     */
    int syncUpdate(Group group);
}
