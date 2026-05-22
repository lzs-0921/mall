package com.lzs.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.lzs.mall.common.result.Result;
import com.lzs.mall.user.dto.MenuSaveDTO;
import com.lzs.mall.user.service.MenuService;
import com.lzs.mall.user.vo.MenuVO;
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

@Tag(name = "后台-菜单管理")
@RestController
@RequestMapping("/admin/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @Operation(summary = "菜单树")
    @SaCheckPermission("menu:list")
    @GetMapping("/tree")
    public Result<List<MenuVO>> tree() {
        return Result.success(menuService.tree());
    }

    @Operation(summary = "新增/修改菜单")
    @SaCheckPermission("menu:edit")
    @PostMapping
    public Result<Long> save(@Validated @RequestBody MenuSaveDTO dto) {
        return Result.success(menuService.save(dto));
    }

    @Operation(summary = "删除菜单")
    @SaCheckPermission("menu:delete")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.delete(id);
        return Result.success();
    }
}
