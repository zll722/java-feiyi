package com.ich.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应体
 *
 * @param <T> 业务数据类型
 */
@Data
public class Result<T> implements Serializable {

    private Integer code;
    private String  message;
    private T       data;

    private Result() {}

    /** 成功（无数据） */
    public static <T> Result<T> ok() {
        return ok(null);
    }

    /** 成功（含数据） */
    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code    = ResultCode.SUCCESS.getCode();
        r.message = ResultCode.SUCCESS.getMessage();
        r.data    = data;
        return r;
    }

    /** 别名：成功（无数据） */
    public static <T> Result<T> success() {
        return ok();
    }

    /** 别名：成功（含数据） */
    public static <T> Result<T> success(T data) {
        return ok(data);
    }

    /** 业务失败 */
    public static <T> Result<T> fail(String message) {
        return fail(ResultCode.BUSINESS_ERROR.getCode(), message);
    }

    /** 失败（指定码+消息） */
    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> r = new Result<>();
        r.code    = code;
        r.message = message;
        r.data    = null;
        return r;
    }

    /** 失败（使用枚举） */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return fail(resultCode.getCode(), resultCode.getMessage());
    }
}
