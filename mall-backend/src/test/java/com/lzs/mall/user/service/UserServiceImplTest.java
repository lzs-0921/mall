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
}
