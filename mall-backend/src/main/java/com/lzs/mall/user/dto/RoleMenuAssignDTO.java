package com.lzs.mall.user.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class RoleMenuAssignDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "roleId 不能为空")
    private Long roleId;

    private List<Long> menuIds;
}
