package com.enn.memory.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据访问异常
 */
@Getter
@AllArgsConstructor
public class DataAccessException extends RuntimeException {

    private final Integer code;
    private final String message;

    public DataAccessException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
        this.message = message;
    }
}
