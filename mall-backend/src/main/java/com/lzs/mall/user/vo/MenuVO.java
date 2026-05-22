package com.lzs.mall.user.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class MenuVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private String permCode;
    private Integer type;
    private Integer sort;
    private List<MenuVO> children = new ArrayList<>();
}
