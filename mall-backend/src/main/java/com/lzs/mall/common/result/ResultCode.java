package com.lzs.mall.common.result;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(0, "ok"),
    PARAM_INVALID(40001, "参数错误"),
    UNAUTHORIZED(40100, "未登录"),
    FORBIDDEN(40300, "无权限"),
    NOT_FOUND(40400, "资源不存在"),
    CONFLICT(40900, "资源冲突"),
    SYSTEM_ERROR(50000, "系统繁忙"),

    USER_NOT_EXIST(60101, "用户不存在"),
    USER_PASSWORD_WRONG(60102, "用户名或密码错误"),
    USER_USERNAME_EXIST(60103, "用户名已存在"),

    PRODUCT_OFF_SHELF(60201, "商品已下架"),
    STOCK_NOT_ENOUGH(60202, "库存不足"),

    ORDER_STATUS_INVALID(60301, "订单状态不允许该操作"),
    ORDER_TIMEOUT(60302, "订单已超时"),
    ORDER_NOT_EXIST(60303, "订单不存在"),

    COUPON_USED(60401, "优惠券已使用"),
    COUPON_EXPIRED(60402, "优惠券已过期"),
    COUPON_NOT_AVAILABLE(60403, "优惠券不可用");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
