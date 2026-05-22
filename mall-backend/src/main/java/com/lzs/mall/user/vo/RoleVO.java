package com.lzs.mall.user.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class RoleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String code;
    private String description;
}
