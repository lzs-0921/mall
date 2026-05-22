package com.lzs.mall.user.security;

import cn.dev33.satoken.stp.StpInterface;
import com.lzs.mall.user.service.MenuService;
import com.lzs.mall.user.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final RoleService roleService;
    private final MenuService menuService;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return menuService.permsByUserId(Long.valueOf(loginId.toString()));
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return roleService.codesByUserId(Long.valueOf(loginId.toString()));
    }
}
