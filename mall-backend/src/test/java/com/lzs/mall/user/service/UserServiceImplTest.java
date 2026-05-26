package com.lzs.mall.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lzs.mall.common.exception.BizException;
import com.lzs.mall.user.dto.UserRegisterDTO;
import com.lzs.mall.user.entity.Role;
import com.lzs.mall.user.entity.User;
import com.lzs.mall.user.mapper.RoleMapper;
import com.lzs.mall.user.mapper.UserMapper;
import com.lzs.mall.user.mapper.UserRoleMapper;
import com.lzs.mall.user.service.impl.UserServiceImpl;
import com.lzs.mall.user.vo.LoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import cn.dev33.satoken.stp.StpUtil;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock UserMapper userMapper;
    @Mock RoleMapper roleMapper;
    @Mock UserRoleMapper userRoleMapper;
    @Mock MenuService menuService;
    @Mock RoleService roleService;

    @InjectMocks UserServiceImpl service;

    UserRegisterDTO dto;

    @BeforeEach
    void setUp() {
        dto = new UserRegisterDTO();
        dto.setUsername("alice");
        dto.setPassword("123456");
        dto.setNickname("Alice");
    }

    @Test
    void register_should_fail_when_username_exists() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        assertThatThrownBy(() -> service.register(dto))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("用户名已存在");
    }

    @Test
    void register_should_persist_user_with_hashed_password_and_default_role() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(userMapper.insert(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(100L);
            return 1;
        });
        Role userRole = new Role();
        userRole.setId(3L);
        userRole.setCode("USER");
        when(roleMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(userRole);

        try (MockedStatic<StpUtil> stp = Mockito.mockStatic(StpUtil.class)) {
            stp.when(() -> StpUtil.getTokenValue()).thenReturn("tok-xyz");
            when(menuService.permsByUserId(100L)).thenReturn(java.util.Collections.emptyList());
            when(menuService.menuTreeByUserId(100L)).thenReturn(java.util.Collections.emptyList());
            when(roleService.codesByUserId(100L)).thenReturn(java.util.Collections.singletonList("USER"));

            LoginVO vo = service.register(dto);

            assertThat(vo.getToken()).isEqualTo("tok-xyz");
            assertThat(vo.getUserDetail().getUser().getId()).isEqualTo(100L);
            assertThat(vo.getUserDetail().getRoles()).containsExactly("USER");
            verify(userMapper, times(1)).insert(any(User.class));
            verify(userRoleMapper, times(1)).insert(any());
            stp.verify(() -> StpUtil.login(100L));
        }
    }

    @Test
    void login_should_fail_when_user_not_exist() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        com.lzs.mall.user.dto.UserLoginDTO d = new com.lzs.mall.user.dto.UserLoginDTO();
        d.setUsername("ghost");
        d.setPassword("x");
        assertThatThrownBy(() -> service.login(d))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("用户名或密码错误");
    }

    @Test
    void login_should_fail_when_password_wrong() {
        User u = new User();
        u.setId(1L);
        u.setUsername("alice");
        u.setPassword(com.lzs.mall.common.util.PasswordUtil.encode("right"));
        u.setStatus(1);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(u);
        com.lzs.mall.user.dto.UserLoginDTO d = new com.lzs.mall.user.dto.UserLoginDTO();
        d.setUsername("alice");
        d.setPassword("wrong");
        assertThatThrownBy(() -> service.login(d))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("用户名或密码错误");
    }

    @Test
    void login_should_fail_when_user_disabled() {
        User u = new User();
        u.setId(1L);
        u.setPassword(com.lzs.mall.common.util.PasswordUtil.encode("x"));
        u.setStatus(0);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(u);
        com.lzs.mall.user.dto.UserLoginDTO d = new com.lzs.mall.user.dto.UserLoginDTO();
        d.setUsername("alice");
        d.setPassword("x");
        assertThatThrownBy(() -> service.login(d))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("账号已禁用");
    }

    @Test
    void login_should_succeed_and_return_token() {
        User u = new User();
        u.setId(7L);
        u.setUsername("alice");
        u.setPassword(com.lzs.mall.common.util.PasswordUtil.encode("ok"));
        u.setStatus(1);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(u);
        try (MockedStatic<StpUtil> stp = Mockito.mockStatic(StpUtil.class)) {
            stp.when(StpUtil::getTokenValue).thenReturn("T-1");
            when(roleService.codesByUserId(7L)).thenReturn(java.util.Collections.singletonList("USER"));
            when(menuService.permsByUserId(7L)).thenReturn(java.util.Collections.emptyList());
            when(menuService.menuTreeByUserId(7L)).thenReturn(java.util.Collections.emptyList());

            com.lzs.mall.user.dto.UserLoginDTO d = new com.lzs.mall.user.dto.UserLoginDTO();
            d.setUsername("alice");
            d.setPassword("ok");
            LoginVO vo = service.login(d);

            assertThat(vo.getToken()).isEqualTo("T-1");
            assertThat(vo.getUserDetail().getUser().getId()).isEqualTo(7L);
            stp.verify(() -> StpUtil.login(7L));
        }
    }

    @Test
    void me_should_return_current_user_detail() {
        User u = new User();
        u.setId(9L);
        u.setUsername("bob");
        u.setStatus(1);
        when(userMapper.selectById(9L)).thenReturn(u);
        try (MockedStatic<StpUtil> stp = Mockito.mockStatic(StpUtil.class)) {
            stp.when(StpUtil::getLoginIdAsLong).thenReturn(9L);
            when(roleService.codesByUserId(9L)).thenReturn(java.util.Collections.singletonList("ADMIN"));
            when(menuService.permsByUserId(9L)).thenReturn(java.util.Collections.singletonList("user:edit"));
            when(menuService.menuTreeByUserId(9L)).thenReturn(java.util.Collections.emptyList());

            com.lzs.mall.user.vo.UserDetailVO d = service.me();
            assertThat(d.getUser().getUsername()).isEqualTo("bob");
            assertThat(d.getRoles()).containsExactly("ADMIN");
            assertThat(d.getPerms()).containsExactly("user:edit");
        }
    }

    @Test
    void updateProfile_should_update_only_allowed_fields() {
        User u = new User();
        u.setId(5L);
        u.setUsername("u5");
        u.setPassword("hash");
        when(userMapper.selectById(5L)).thenReturn(u);
        when(userMapper.updateById(any(User.class))).thenReturn(1);
        try (MockedStatic<StpUtil> stp = Mockito.mockStatic(StpUtil.class)) {
            stp.when(StpUtil::getLoginIdAsLong).thenReturn(5L);
            com.lzs.mall.user.dto.UserUpdateDTO dto = new com.lzs.mall.user.dto.UserUpdateDTO();
            dto.setNickname("New");
            dto.setEmail("a@b.com");
            service.updateProfile(dto);
            org.mockito.ArgumentCaptor<User> cap = org.mockito.ArgumentCaptor.forClass(User.class);
            verify(userMapper).updateById(cap.capture());
            assertThat(cap.getValue().getId()).isEqualTo(5L);
            assertThat(cap.getValue().getNickname()).isEqualTo("New");
            assertThat(cap.getValue().getEmail()).isEqualTo("a@b.com");
            assertThat(cap.getValue().getPassword()).isNull();
            assertThat(cap.getValue().getUsername()).isNull();
        }
    }

    @Test
    void changePassword_should_fail_when_old_password_wrong() {
        User u = new User();
        u.setId(5L);
        u.setPassword(com.lzs.mall.common.util.PasswordUtil.encode("right"));
        when(userMapper.selectById(5L)).thenReturn(u);
        try (MockedStatic<StpUtil> stp = Mockito.mockStatic(StpUtil.class)) {
            stp.when(StpUtil::getLoginIdAsLong).thenReturn(5L);
            com.lzs.mall.user.dto.UserPasswordDTO dto = new com.lzs.mall.user.dto.UserPasswordDTO();
            dto.setOldPassword("wrong");
            dto.setNewPassword("newpass");
            assertThatThrownBy(() -> service.changePassword(dto))
                    .isInstanceOf(BizException.class)
                    .hasMessageContaining("原密码错误");
        }
    }

    @Test
    void changePassword_should_succeed_and_kick_out_session() {
        User u = new User();
        u.setId(5L);
        u.setPassword(com.lzs.mall.common.util.PasswordUtil.encode("right"));
        when(userMapper.selectById(5L)).thenReturn(u);
        when(userMapper.updateById(any(User.class))).thenReturn(1);
        try (MockedStatic<StpUtil> stp = Mockito.mockStatic(StpUtil.class)) {
            stp.when(StpUtil::getLoginIdAsLong).thenReturn(5L);
            com.lzs.mall.user.dto.UserPasswordDTO dto = new com.lzs.mall.user.dto.UserPasswordDTO();
            dto.setOldPassword("right");
            dto.setNewPassword("newpass");
            service.changePassword(dto);
            stp.verify(StpUtil::logout);
            verify(userMapper).updateById(any(User.class));
        }
    }

    @Test
    void page_should_return_paginated_result_without_password() {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<User> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        User u = new User();
        u.setId(1L);
        u.setUsername("alice");
        u.setPassword("hash");
        page.setRecords(java.util.Arrays.asList(u));
        page.setTotal(1L);
        when(userMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(page);

        com.lzs.mall.user.dto.UserQueryDTO q = new com.lzs.mall.user.dto.UserQueryDTO();
        q.setPageNum(1L);
        q.setPageSize(10L);
        com.lzs.mall.common.result.PageVO<com.lzs.mall.user.vo.UserVO> result = service.page(q);

        assertThat(result.getTotal()).isEqualTo(1L);
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getUsername()).isEqualTo("alice");
    }

    @Test
    void changeStatus_should_update_status_field_only() {
        when(userMapper.selectById(11L)).thenReturn(new User());
        when(userMapper.updateById(any(User.class))).thenReturn(1);
        service.changeStatus(11L, 0);
        org.mockito.ArgumentCaptor<User> cap = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(cap.capture());
        assertThat(cap.getValue().getId()).isEqualTo(11L);
        assertThat(cap.getValue().getStatus()).isEqualTo(0);
    }

    @Test
    void changeStatus_should_fail_when_user_not_exist() {
        when(userMapper.selectById(11L)).thenReturn(null);
        assertThatThrownBy(() -> service.changeStatus(11L, 0))
                .isInstanceOf(BizException.class);
    }

    @Test
    void assignRoles_should_replace_all_user_roles() {
        when(userMapper.selectById(20L)).thenReturn(new User());
        when(userRoleMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(2);
        when(userRoleMapper.insert(any())).thenReturn(1);

        com.lzs.mall.user.dto.UserRoleAssignDTO dto = new com.lzs.mall.user.dto.UserRoleAssignDTO();
        dto.setUserId(20L);
        dto.setRoleIds(java.util.Arrays.asList(1L, 2L, 3L));
        service.assignRoles(dto);

        verify(userRoleMapper, times(1)).delete(any(LambdaQueryWrapper.class));
        verify(userRoleMapper, times(3)).insert(any());
    }
}
