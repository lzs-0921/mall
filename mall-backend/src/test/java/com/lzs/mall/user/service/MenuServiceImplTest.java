package com.lzs.mall.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lzs.mall.user.entity.Menu;
import com.lzs.mall.user.entity.RoleMenu;
import com.lzs.mall.user.entity.UserRole;
import com.lzs.mall.user.mapper.MenuMapper;
import com.lzs.mall.user.mapper.RoleMenuMapper;
import com.lzs.mall.user.mapper.UserRoleMapper;
import com.lzs.mall.user.service.impl.MenuServiceImpl;
import com.lzs.mall.user.vo.MenuVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MenuServiceImplTest {

    @Mock MenuMapper menuMapper;
    @Mock UserRoleMapper userRoleMapper;
    @Mock RoleMenuMapper roleMenuMapper;
    @InjectMocks MenuServiceImpl service;

    private Menu menu(long id, long parent, String name, int type, String perm) {
        Menu m = new Menu();
        m.setId(id);
        m.setParentId(parent);
        m.setName(name);
        m.setType(type);
        m.setPermCode(perm);
        m.setSort(0);
        return m;
    }

    @Test
    void tree_should_build_two_level_hierarchy() {
        when(menuMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(
                menu(1L, 0L, "商品", 1, null),
                menu(2L, 1L, "SPU列表", 2, null),
                menu(3L, 2L, "新增", 3, "product:add")));
        List<MenuVO> tree = service.tree();
        assertThat(tree).hasSize(1);
        assertThat(tree.get(0).getChildren()).hasSize(1);
        assertThat(tree.get(0).getChildren().get(0).getChildren()).hasSize(1);
    }

    @Test
    void menuTreeByUserId_should_exclude_buttons() {
        UserRole ur = new UserRole(); ur.setRoleId(1L);
        when(userRoleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(ur));
        RoleMenu rm1 = new RoleMenu(); rm1.setMenuId(1L);
        RoleMenu rm2 = new RoleMenu(); rm2.setMenuId(2L);
        RoleMenu rm3 = new RoleMenu(); rm3.setMenuId(3L);
        when(roleMenuMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(rm1, rm2, rm3));
        when(menuMapper.selectBatchIds(any())).thenReturn(Arrays.asList(
                menu(1L, 0L, "商品", 1, null),
                menu(2L, 1L, "SPU列表", 2, null),
                menu(3L, 2L, "新增", 3, "product:add")));
        List<MenuVO> tree = service.menuTreeByUserId(8L);
        assertThat(tree).hasSize(1);
        assertThat(tree.get(0).getChildren()).hasSize(1);
        assertThat(tree.get(0).getChildren().get(0).getChildren()).isEmpty();
    }

    @Test
    void permsByUserId_should_return_button_perm_codes_only() {
        UserRole ur = new UserRole(); ur.setRoleId(1L);
        when(userRoleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(ur));
        RoleMenu rm1 = new RoleMenu(); rm1.setMenuId(1L);
        RoleMenu rm3 = new RoleMenu(); rm3.setMenuId(3L);
        when(roleMenuMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(rm1, rm3));
        when(menuMapper.selectBatchIds(any())).thenReturn(Arrays.asList(
                menu(1L, 0L, "商品", 1, null),
                menu(3L, 2L, "新增", 3, "product:add")));
        List<String> perms = service.permsByUserId(8L);
        assertThat(perms).containsExactly("product:add");
    }

    @Test
    void permsByUserId_should_return_empty_when_no_role() {
        when(userRoleMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(java.util.Collections.emptyList());
        assertThat(service.permsByUserId(8L)).isEmpty();
    }

    @Test
    void menuIdsByRoleId_should_return_associated_ids() {
        RoleMenu rm = new RoleMenu(); rm.setMenuId(7L);
        when(roleMenuMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(rm));
        assertThat(service.menuIdsByRoleId(1L)).containsExactly(7L);
    }
}
