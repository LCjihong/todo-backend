package com.jared.todo.model;

import lombok.Data;

@Data
public class ChangePasswordParams {
    Integer id;
    String oldPassword;
    String newPassword;
}
