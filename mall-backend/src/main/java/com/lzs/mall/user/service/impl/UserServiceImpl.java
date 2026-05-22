package com.lzs.mall.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lzs.mall.common.exception.BizException;
import com.lzs.mall.common.result.PageVO;
import com.lzs.mall.common.result.ResultCode;
import com.lzs.mall.common.util.PasswordUtil;
import com.lzs.mall.user.dto.UserLoginDTO;
import com.lzs.mall.user.dto.UserPasswordDTO;
import com.lzs.mall.user.dto.UserQueryDTO;
import com.lzs.mall.user.dto.UserRegisterDTO;
import com.lzs.mall.user.dto.UserRoleAssignDTO;
import com.lzs.mall.user.dto.UserUpdateDTO;
import com.lzs.mall.user.entity.Role;
import com.lzs.mall.user.entity.User;
import com.lzs.mall.user.entity.UserRole;
import com.lzs.mall.user.mapper.RoleMapper;
import com.lzs.mall.user.mapper.UserMapper;
import com.lzs.mall.user.mapper.UserRoleMapper;
import com.lzs.mall.user.service.MenuService;
import com.lzs.mall.user.service.RoleService;
import com.lzs.mall.user.service.UserService;
import com.lzs.mall.user.vo.LoginVO;
import com.lzs.mall.user.vo.UserDetailVO;
import com.lzs.mall.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleService roleService;
    private final MenuService menuService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(UserRegisterDTO dto) {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (exists != null && exists > 0) {
            throw new BizException(ResultCode.USER_USERNAME_EXIST);
        }
        User user = new User();
        BeanUtil.copyProperties(dto, user);
        user.setPassword(PasswordUtil.encode(dto.getPassword()));
        user.setStatus(1);
        userMapper.insert(user);

        Role userRole = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getCode, "USER"));
        if (userRole == null) {
            throw new BizException(ResultCode.SYSTEM_ERROR, "默认角色 USER 未初始化");
        }
        UserRole ur = new UserRole();
        ur.setUserId(user.getId());
        ur.setRoleId(userRole.getId());
        userRoleMapper.insert(ur);

        StpUtil.login(user.getId());
        return buildLoginVO(user, StpUtil.getTokenValue());
    }

    @Override
    public LoginVO login(UserLoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || !PasswordUtil.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(ResultCode.USER_PASSWORD_WRONG);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已禁用");
        }
        StpUtil.login(user.getId());
        return buildLoginVO(user, StpUtil.getTokenValue());
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    @Override
    public UserDetailVO me() {
        Long uid = StpUtil.getLoginIdAsLong();
        User user = userMapper.selectById(uid);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        UserVO uv = new UserVO();
        BeanUtil.copyProperties(user, uv);
        UserDetailVO d = new UserDetailVO();
        d.setUser(uv);
        d.setRoles(roleService.codesByUserId(uid));
        d.setPerms(menuService.permsByUserId(uid));
        d.setMenus(menuService.menuTreeByUserId(uid));
        return d;
    }
    @Override
    public void updateProfile(UserUpdateDTO dto) {
        Long uid = StpUtil.getLoginIdAsLong();
        User exists = userMapper.selectById(uid);
        if (exists == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        User patch = new User();
        patch.setId(uid);
        patch.setNickname(dto.getNickname());
        patch.setPhone(dto.getPhone());
        patch.setEmail(dto.getEmail());
        patch.setAvatar(dto.getAvatar());
        userMapper.updateById(patch);
    }

    @Override
    public void changePassword(UserPasswordDTO dto) {
        Long uid = StpUtil.getLoginIdAsLong();
        User user = userMapper.selectById(uid);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        if (!PasswordUtil.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BizException(ResultCode.PARAM_INVALID, "原密码错误");
        }
        User patch = new User();
        patch.setId(uid);
        patch.setPassword(PasswordUtil.encode(dto.getNewPassword()));
        userMapper.updateById(patch);
        StpUtil.logout();
    }
    @Override
    public PageVO<UserVO> page(UserQueryDTO query) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<User> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                        query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
        if (cn.hutool.core.util.StrUtil.isNotBlank(query.getUsername())) {
            w.like(User::getUsername, query.getUsername());
        }
        if (cn.hutool.core.util.StrUtil.isNotBlank(query.getPhone())) {
            w.eq(User::getPhone, query.getPhone());
        }
        if (query.getStatus() != null) {
            w.eq(User::getStatus, query.getStatus());
        }
        w.orderByDesc(User::getId);
        page = userMapper.selectPage(page, w);
        java.util.List<UserVO> records = page.getRecords().stream().map(u -> {
            UserVO v = new UserVO();
            BeanUtil.copyProperties(u, v);
            return v;
        }).collect(java.util.stream.Collectors.toList());
        return PageVO.of(records, page.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public void changeStatus(Long userId, Integer status) {
        User exists = userMapper.selectById(userId);
        if (exists == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        User patch = new User();
        patch.setId(userId);
        patch.setStatus(status);
        userMapper.updateById(patch);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(UserRoleAssignDTO dto) {
        User exists = userMapper.selectById(dto.getUserId());
        if (exists == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, dto.getUserId()));
        for (Long rid : dto.getRoleIds()) {
            UserRole ur = new UserRole();
            ur.setUserId(dto.getUserId());
            ur.setRoleId(rid);
            userRoleMapper.insert(ur);
        }
    }

    private LoginVO buildLoginVO(User user, String token) {
        UserVO uv = new UserVO();
        BeanUtil.copyProperties(user, uv);
        UserDetailVO d = new UserDetailVO();
        d.setUser(uv);
        d.setRoles(roleService.codesByUserId(user.getId()));
        d.setPerms(menuService.permsByUserId(user.getId()));
        d.setMenus(menuService.menuTreeByUserId(user.getId()));
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserDetail(d);
        return vo;
    }
}
