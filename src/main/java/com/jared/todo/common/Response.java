package com.jared.todo.common;

import lombok.Getter;

/**
 * 统一响应类
 * <p>
 * 所有 API 接口统一使用此类作为返回值，确保响应格式一致。
 * </p>
 *
 * <p>响应结构：</p>
 * <ul>
 *     <li>code: 业务状态码（200 表示成功，4xx 表示客户端错误，5xx 表示服务端错误）</li>
 *     <li>success: 请求是否成功的布尔标识</li>
 *     <li>message: 响应消息，成功时为 "success"，失败时为具体错误信息</li>
 *     <li>data: 响应数据，失败时通常为 null</li>
 * </ul>
 *
 * <p>
 * 注意：此类设计为不可变对象（只有 Getter，没有 Setter），
 * 一旦创建后不应修改其内部状态，这是一种良好的设计实践。
 * </p>
 *
 * @param <T> 响应数据的类型
 */
@Getter
public class Response<T> {
    private final int code;
    private final String message;
    private final boolean success;
    private final T data;

    /**
     * 私有构造函数，通过静态工厂方法创建实例
     */
    private Response(int code, boolean success, String message, T data) {
        this.code = code;
        this.success = success;
        this.message = message;
        this.data = data;
    }

    /**
     * 创建成功响应（带数据）
     *
     * @param data 响应数据
     * @return 成功响应对象
     */
    public static <T> Response<T> success(T data) {
        return new Response<>(200, true, "success", data);
    }

    /**
     * 创建成功响应（带自定义消息，无数据）
     *
     * @param message 成功消息
     * @return 成功响应对象
     */
    public static <T> Response<T> success(String message) {
        return new Response<>(200, true, message, null);
    }

    /**
     * 创建成功响应（无数据）
     *
     * @return 成功响应对象
     */
    public static <T> Response<T> success() {
        return new Response<>(200, true, "success", null);
    }

    /**
     * 创建错误响应（带状态码、消息和数据）
     *
     * @param code    错误状态码
     * @param message 错误消息
     * @param data    错误详情数据（如验证错误的字段信息）
     * @return 错误响应对象
     */
    public static <T> Response<T> error(int code, String message, T data) {
        return new Response<>(code, false, message, data);
    }

    /**
     * 创建错误响应（带状态码和消息）
     *
     * @param code    错误状态码
     * @param message 错误消息
     * @return 错误响应对象
     */
    public static <T> Response<T> error(int code, String message) {
        return new Response<>(code, false, message, null);
    }

    /**
     * 创建错误响应（仅状态码）
     *
     * @param code 错误状态码
     * @return 错误响应对象
     */
    public static <T> Response<T> error(int code) {
        return new Response<>(code, false, "", null);
    }

    /**
     * 创建错误响应（仅消息，默认状态码 400）
     *
     * @param message 错误消息
     * @return 错误响应对象
     */
    public static <T> Response<T> error(String message) {
        return new Response<>(400, false, message, null);
    }
}
