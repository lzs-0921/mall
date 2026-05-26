package com.lzs.mall.user.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class UserRoleAssignDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "userId 不能为空")
    private Long userId;

    @NotEmpty(message = "roleIds 不能为空")
    private List<Long> roleIds;
}
