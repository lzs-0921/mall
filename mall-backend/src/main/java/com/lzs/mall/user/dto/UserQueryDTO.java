package com.lzs.mall.user.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import java.io.Serializable;

@Data
public class UserQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;
    private String phone;
    private Integer status;

    @Min(value = 1, message = "pageNum 至少为 1")
    private Long pageNum = 1L;

    @Min(value = 1, message = "pageSize 至少为 1")
    private Long pageSize = 10L;
}
