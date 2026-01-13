package com.enn.memory.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据不存在异常
 */
@Getter
@AllArgsConstructor
public class DataNotFoundException extends RuntimeException {

    private final Integer code;
    private final String message;

    public DataNotFoundException(String message) {
        super(message);
        this.code = 404;
        this.message = message;
    }
}
