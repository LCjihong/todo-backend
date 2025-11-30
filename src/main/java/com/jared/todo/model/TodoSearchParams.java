package com.jared.todo.model;

import lombok.Data;

@Data
public class TodoSearchParams {
    String keywords;
    Integer userId;
}
