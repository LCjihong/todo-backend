package com.jared.todo.model;

import lombok.Data;

import java.util.Date;

@Data
public class Todo {
    private Integer todoId;
    private String title;
    private String description;
    private Boolean isCompleted;
    private Integer groupId;
    private Integer userId;
    private Date createTime;
}
