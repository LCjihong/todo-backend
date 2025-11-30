package com.jared.todo.exception;

import com.jared.todo.common.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 * <p>
 * 使用 @RestControllerAdvice 注解，统一处理所有 Controller 抛出的异常，
 * 避免在每个 Controller 中重复编写 try-catch 逻辑，提高代码可维护性。
 * </p>
 *
 * <p>主要功能：</p>
 * <ul>
 *     <li>捕获参数验证失败的异常（@Valid 验证不通过时）</li>
 *     <li>捕获请求参数缺失的异常</li>
 *     <li>捕获请求体格式错误的异常（如 JSON 解析失败）</li>
 *     <li>捕获参数类型不匹配的异常</li>
 *     <li>捕获其他未预期的异常，返回统一格式的错误响应</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理参数验证失败异常
     * <p>
     * 当使用 @Valid 注解验证请求体时，如果验证不通过会抛出此异常。
     * 此方法将所有验证错误收集起来，返回给前端，便于用户了解具体哪些字段有问题。
     * </p>
     *
     * @param ex 参数验证异常
     * @return 包含详细错误信息的响应
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // 收集所有验证错误，key 为字段名，value 为错误信息
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        logger.warn("参数验证失败: {}", errors);
        return Response.error(400, "参数验证失败", errors);
    }

    /**
     * 处理请求参数缺失异常
     * <p>
     * 当必需的请求参数（@RequestParam）未提供时抛出此异常。
     * </p>
     *
     * @param ex 参数缺失异常
     * @return 错误响应
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Void> handleMissingParams(MissingServletRequestParameterException ex) {
        String message = String.format("缺少必需的参数: %s", ex.getParameterName());
        logger.warn(message);
        return Response.error(400, message);
    }

    /**
     * 处理请求体格式错误异常
     * <p>
     * 当请求体无法被正确解析时（如 JSON 格式错误）抛出此异常。
     * </p>
     *
     * @param ex 消息不可读异常
     * @return 错误响应
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        logger.warn("请求体格式错误: {}", ex.getMessage());
        return Response.error(400, "请求体格式错误，请检查 JSON 格式是否正确");
    }

    /**
     * 处理参数类型不匹配异常
     * <p>
     * 当路径参数或请求参数类型转换失败时抛出此异常（如期望 Integer 但传入了字符串）。
     * </p>
     *
     * @param ex 参数类型不匹配异常
     * @return 错误响应
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Void> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = String.format("参数类型错误: '%s' 应为 %s 类型",
                ex.getName(), ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "未知");
        logger.warn(message);
        return Response.error(400, message);
    }

    /**
     * 处理其他未预期的异常
     * <p>
     * 作为兜底的异常处理器，捕获所有未被其他处理器捕获的异常。
     * 出于安全考虑，不向前端暴露具体的错误信息，只返回通用错误提示。
     * 详细错误信息会记录到日志中，便于问题排查。
     * </p>
     *
     * @param ex 异常
     * @return 错误响应
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Response<Void> handleAllExceptions(Exception ex) {
        // 记录详细的异常堆栈信息到日志，便于排查问题
        logger.error("服务器内部错误: ", ex);
        // 不向前端暴露具体错误信息，避免敏感信息泄露
        return Response.error(500, "服务器内部错误，请稍后重试");
    }
}

