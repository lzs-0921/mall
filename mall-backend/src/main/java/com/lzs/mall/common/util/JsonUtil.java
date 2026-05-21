package com.lzs.mall.common.util;

import cn.hutool.json.JSONUtil;

public final class JsonUtil {

    private JsonUtil() {}

    public static String toJson(Object obj) {
        return obj == null ? null : JSONUtil.toJsonStr(obj);
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        return json == null ? null : JSONUtil.toBean(json, clazz);
    }
}
