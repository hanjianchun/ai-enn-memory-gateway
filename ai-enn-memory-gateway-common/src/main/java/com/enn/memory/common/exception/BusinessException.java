package com.enn.memory.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务异常
 */
@Getter
@AllArgsConstructor
public class BusinessException extends RuntimeException {

    private final Integer code;
    private final String message;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
        this.message = message;
    }
}
