package com.lzs.mall.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class MenuSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "parentId 不能为空")
    private Long parentId;

    @NotBlank(message = "菜单名不能为空")
    private String name;

    private String path;
    private String component;
    private String permCode;

    @NotNull(message = "type 不能为空")
    private Integer type;

    private Integer sort = 0;
}
