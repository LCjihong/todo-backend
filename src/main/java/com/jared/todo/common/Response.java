package com.jared.todo.common;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Response<T> {
    private int code;
    private String message;
    private boolean success;
    private T data;

    public Response() {}
    public Response(int code, boolean success, String message, T data) {
        this.code = code;
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> Response<T> success(T data) {
        return new Response<T>(200, true, "success", data);
    }
    public static <T> Response<T> success(String message) {
        return new Response<T>(200, true, message, null);
    }
    public static <T> Response<T> success() {
        return new Response<T>(200, true, "success", null);
    }


    public static <T> Response<T> error(int code, String message, T data) {
        return new Response<T>(code, false, message, data);
    }
    public static <T> Response<T> error(int code, String message) {
        return new Response<T>(code, false, message, null);
    }
    public static <T> Response<T> error(int code) {
        return new Response<T>(code, false, "", null);
    }
    public static <T> Response<T> error(String message) {
        return new Response<T>(400, false, message, null);
    }
}
