package com.lzs.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.lzs.mall.common.result.PageVO;
import com.lzs.mall.common.result.Result;
import com.lzs.mall.user.dto.UserQueryDTO;
import com.lzs.mall.user.dto.UserRoleAssignDTO;
import com.lzs.mall.user.service.UserService;
import com.lzs.mall.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台-用户管理")
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @Operation(summary = "用户分页查询")
    @SaCheckPermission("user:list")
    @GetMapping
    public Result<PageVO<UserVO>> page(@Validated UserQueryDTO query) {
        return Result.success(userService.page(query));
    }

    @Operation(summary = "启用/禁用用户")
    @SaCheckPermission("user:edit")
    @PatchMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.changeStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "分配用户角色")
    @SaCheckPermission("user:assignRole")
    @PostMapping("/roles")
    public Result<Void> assignRoles(@Validated @RequestBody UserRoleAssignDTO dto) {
        userService.assignRoles(dto);
        return Result.success();
    }
}
