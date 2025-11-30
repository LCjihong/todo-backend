package com.jared.todo.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class TodoUpdateParams extends Todo{
    private Boolean isChangeGroup;
}
