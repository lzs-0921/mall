package com.lzs.mall.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lzs.mall.common.exception.BizException;
import com.lzs.mall.common.result.ResultCode;
import com.lzs.mall.user.dto.MenuSaveDTO;
import com.lzs.mall.user.entity.Menu;
import com.lzs.mall.user.entity.RoleMenu;
import com.lzs.mall.user.entity.UserRole;
import com.lzs.mall.user.mapper.MenuMapper;
import com.lzs.mall.user.mapper.RoleMenuMapper;
import com.lzs.mall.user.mapper.UserRoleMapper;
import com.lzs.mall.user.service.MenuService;
import com.lzs.mall.user.vo.MenuVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuMapper menuMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMenuMapper roleMenuMapper;

    @Override
    public List<MenuVO> tree() {
        List<Menu> all = menuMapper.selectList(new LambdaQueryWrapper<Menu>().orderByAsc(Menu::getSort));
        return buildTree(all);
    }

    @Override
    public Long save(MenuSaveDTO dto) {
        Menu m = new Menu();
        BeanUtil.copyProperties(dto, m);
        if (dto.getId() == null) {
            menuMapper.insert(m);
        } else {
            menuMapper.updateById(m);
        }
        return m.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Long children = menuMapper.selectCount(new LambdaQueryWrapper<Menu>().eq(Menu::getParentId, id));
        if (children != null && children > 0) {
            throw new BizException(ResultCode.CONFLICT, "存在子菜单，禁止删除");
        }
        menuMapper.deleteById(id);
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getMenuId, id));
    }

    @Override
    public List<MenuVO> menuTreeByUserId(Long userId) {
        List<Menu> menus = userMenus(userId);
        List<Menu> filtered = menus.stream()
                .filter(m -> m.getType() != null && m.getType() != 3)
                .collect(Collectors.toList());
        return buildTree(filtered);
    }

    @Override
    public List<String> permsByUserId(Long userId) {
        return userMenus(userId).stream()
                .filter(m -> m.getType() != null && m.getType() == 3)
                .map(Menu::getPermCode)
                .filter(s -> s != null && !s.isEmpty())
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> menuIdsByRoleId(Long roleId) {
        return roleMenuMapper.selectList(new LambdaQueryWrapper<RoleMenu>()
                        .eq(RoleMenu::getRoleId, roleId))
                .stream().map(RoleMenu::getMenuId).collect(Collectors.toList());
    }

    private List<Menu> userMenus(Long userId) {
        List<UserRole> urs = userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId));
        if (CollUtil.isEmpty(urs)) {
            return Collections.emptyList();
        }
        List<Long> rids = urs.stream().map(UserRole::getRoleId).collect(Collectors.toList());
        List<RoleMenu> rms = roleMenuMapper.selectList(new LambdaQueryWrapper<RoleMenu>()
                .in(RoleMenu::getRoleId, rids));
        if (CollUtil.isEmpty(rms)) {
            return Collections.emptyList();
        }
        Set<Long> mids = rms.stream().map(RoleMenu::getMenuId).collect(Collectors.toSet());
        return menuMapper.selectBatchIds(mids);
    }

    private List<MenuVO> buildTree(List<Menu> menus) {
        if (CollUtil.isEmpty(menus)) {
            return Collections.emptyList();
        }
        Map<Long, MenuVO> idMap = new HashMap<>();
        for (Menu m : menus) {
            MenuVO v = new MenuVO();
            BeanUtil.copyProperties(m, v);
            v.setChildren(new ArrayList<>());
            idMap.put(m.getId(), v);
        }
        List<MenuVO> roots = new ArrayList<>();
        for (Menu m : menus) {
            MenuVO node = idMap.get(m.getId());
            Long pid = m.getParentId();
            if (pid == null || pid == 0L || !idMap.containsKey(pid)) {
                roots.add(node);
            } else {
                idMap.get(pid).getChildren().add(node);
            }
        }
        return roots;
    }
}
