package com.lzs.mall.common.exception;

import com.lzs.mall.common.result.ResultCode;
import lombok.Getter;

@Getter
public class BizException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Integer code;

    public BizException(ResultCode rc) {
        super(rc.getMessage());
        this.code = rc.getCode();
    }

    public BizException(ResultCode rc, String message) {
        super(message);
        this.code = rc.getCode();
    }

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
