package org.example.pvpowersystem2.common;


/**
 * 业务异常：Service 层主动抛出的可预期异常，由全局异常处理器统一捕获并返回。
 */
public class BusinessException extends RuntimeException {

    /** 状态码 */
    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }

}
