package com.jared.todo.model;

import lombok.Data;

@Data
public class Group {
    private Integer groupId;
    private String groupName;
    private Integer userId;
}
