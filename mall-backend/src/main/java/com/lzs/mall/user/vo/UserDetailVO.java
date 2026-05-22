package com.lzs.mall.user.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class UserDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private UserVO user;
    private List<String> roles;
    private List<String> perms;
    private List<MenuVO> menus;
}
