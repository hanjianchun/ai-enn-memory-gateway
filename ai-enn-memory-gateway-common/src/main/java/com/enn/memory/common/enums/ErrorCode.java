package com.enn.memory.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(0, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    DATA_NOT_FOUND(404, "数据不存在"),
    DATA_ACCESS_ERROR(500, "数据访问异常"),
    INTERNAL_ERROR(500, "系统内部错误");

    private final Integer code;
    private final String message;
}
