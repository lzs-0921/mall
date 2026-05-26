package com.lzs.mall.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

@Data
public class RoleSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "角色名不能为空")
    @Size(max = 32)
    private String name;

    @NotBlank(message = "角色码不能为空")
    @Size(max = 32)
    private String code;

    @Size(max = 255)
    private String description;
}
