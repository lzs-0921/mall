package com.lzs.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.lzs.mall.common.result.Result;
import com.lzs.mall.user.dto.RoleMenuAssignDTO;
import com.lzs.mall.user.dto.RoleSaveDTO;
import com.lzs.mall.user.service.MenuService;
import com.lzs.mall.user.service.RoleService;
import com.lzs.mall.user.vo.RoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "后台-角色管理")
@RestController
@RequestMapping("/admin/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    private final MenuService menuService;

    @Operation(summary = "角色列表")
    @SaCheckPermission("role:list")
    @GetMapping
    public Result<List<RoleVO>> list() {
        return Result.success(roleService.list());
    }

    @Operation(summary = "新增/修改角色")
    @SaCheckPermission("role:edit")
    @PostMapping
    public Result<Long> save(@Validated @RequestBody RoleSaveDTO dto) {
        return Result.success(roleService.save(dto));
    }

    @Operation(summary = "删除角色")
    @SaCheckPermission("role:delete")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success();
    }

    @Operation(summary = "分配角色菜单")
    @SaCheckPermission("role:assignMenu")
    @PostMapping("/menus")
    public Result<Void> assignMenus(@Validated @RequestBody RoleMenuAssignDTO dto) {
        roleService.assignMenus(dto);
        return Result.success();
    }

    @Operation(summary = "查询角色已分配的菜单ID列表")
    @SaCheckPermission("role:list")
    @GetMapping("/{id}/menus")
    public Result<List<Long>> menuIds(@PathVariable Long id) {
        return Result.success(menuService.menuIdsByRoleId(id));
    }
}
