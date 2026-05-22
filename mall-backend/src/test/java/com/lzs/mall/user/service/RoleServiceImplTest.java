package com.lzs.mall.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lzs.mall.user.dto.RoleMenuAssignDTO;
import com.lzs.mall.user.dto.RoleSaveDTO;
import com.lzs.mall.user.entity.Role;
import com.lzs.mall.user.entity.RoleMenu;
import com.lzs.mall.user.entity.UserRole;
import com.lzs.mall.user.mapper.RoleMapper;
import com.lzs.mall.user.mapper.RoleMenuMapper;
import com.lzs.mall.user.mapper.UserRoleMapper;
import com.lzs.mall.user.service.impl.RoleServiceImpl;
import com.lzs.mall.user.vo.RoleVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock RoleMapper roleMapper;
    @Mock UserRoleMapper userRoleMapper;
    @Mock RoleMenuMapper roleMenuMapper;
    @InjectMocks RoleServiceImpl service;

    @Test
    void list_should_return_all_roles_as_vo() {
        Role r = new Role();
        r.setId(1L);
        r.setName("管理员");
        r.setCode("ADMIN");
        when(roleMapper.selectList(any())).thenReturn(Arrays.asList(r));
        List<RoleVO> result = service.list();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCode()).isEqualTo("ADMIN");
    }

    @Test
    void save_should_insert_when_id_is_null() {
        RoleSaveDTO dto = new RoleSaveDTO();
        dto.setName("运营");
        dto.setCode("OPERATOR");
        when(roleMapper.insert(any(Role.class))).thenAnswer(inv -> {
            Role r = inv.getArgument(0);
            r.setId(99L);
            return 1;
        });
        Long id = service.save(dto);
        assertThat(id).isEqualTo(99L);
        verify(roleMapper).insert(any(Role.class));
    }

    @Test
    void save_should_update_when_id_present() {
        RoleSaveDTO dto = new RoleSaveDTO();
        dto.setId(7L);
        dto.setName("运营");
        dto.setCode("OPERATOR");
        when(roleMapper.updateById(any(Role.class))).thenReturn(1);
        Long id = service.save(dto);
        assertThat(id).isEqualTo(7L);
        verify(roleMapper).updateById(any(Role.class));
    }

    @Test
    void delete_should_remove_role_and_associations() {
        when(roleMapper.deleteById(5L)).thenReturn(1);
        when(userRoleMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(2);
        when(roleMenuMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(3);
        service.delete(5L);
        verify(roleMapper).deleteById(5L);
        verify(userRoleMapper).delete(any(LambdaQueryWrapper.class));
        verify(roleMenuMapper).delete(any(LambdaQueryWrapper.class));
    }

    @Test
    void assignMenus_should_replace_role_menu_associations() {
        when(roleMenuMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(2);
        when(roleMenuMapper.insert(any(RoleMenu.class))).thenReturn(1);
        RoleMenuAssignDTO dto = new RoleMenuAssignDTO();
        dto.setRoleId(1L);
        dto.setMenuIds(Arrays.asList(10L, 11L));
        service.assignMenus(dto);
        verify(roleMenuMapper).delete(any(LambdaQueryWrapper.class));
        verify(roleMenuMapper, times(2)).insert(any(RoleMenu.class));
    }

    @Test
    void codesByUserId_should_return_role_codes() {
        UserRole ur = new UserRole();
        ur.setRoleId(1L);
        when(userRoleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(ur));
        Role r = new Role();
        r.setCode("ADMIN");
        when(roleMapper.selectBatchIds(any())).thenReturn(Arrays.asList(r));
        List<String> codes = service.codesByUserId(8L);
        assertThat(codes).containsExactly("ADMIN");
    }

    @Test
    void codesByUserId_should_return_empty_when_no_user_role() {
        when(userRoleMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(java.util.Collections.emptyList());
        List<String> codes = service.codesByUserId(8L);
        assertThat(codes).isEmpty();
    }
}
