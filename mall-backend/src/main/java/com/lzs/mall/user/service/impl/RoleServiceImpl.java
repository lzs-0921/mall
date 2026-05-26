package com.lzs.mall.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lzs.mall.user.dto.RoleMenuAssignDTO;
import com.lzs.mall.user.dto.RoleSaveDTO;
import com.lzs.mall.user.entity.Role;
import com.lzs.mall.user.entity.RoleMenu;
import com.lzs.mall.user.entity.UserRole;
import com.lzs.mall.user.mapper.RoleMapper;
import com.lzs.mall.user.mapper.RoleMenuMapper;
import com.lzs.mall.user.mapper.UserRoleMapper;
import com.lzs.mall.user.service.RoleService;
import com.lzs.mall.user.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMenuMapper roleMenuMapper;

    @Override
    public List<RoleVO> list() {
        return roleMapper.selectList(new LambdaQueryWrapper<Role>().orderByAsc(Role::getId))
                .stream().map(r -> {
                    RoleVO v = new RoleVO();
                    BeanUtil.copyProperties(r, v);
                    return v;
                }).collect(Collectors.toList());
    }

    @Override
    public Long save(RoleSaveDTO dto) {
        Role r = new Role();
        BeanUtil.copyProperties(dto, r);
        if (dto.getId() == null) {
            roleMapper.insert(r);
        } else {
            roleMapper.updateById(r);
        }
        return r.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        roleMapper.deleteById(id);
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, id));
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(RoleMenuAssignDTO dto) {
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, dto.getRoleId()));
        if (CollUtil.isNotEmpty(dto.getMenuIds())) {
            for (Long mid : dto.getMenuIds()) {
                RoleMenu rm = new RoleMenu();
                rm.setRoleId(dto.getRoleId());
                rm.setMenuId(mid);
                roleMenuMapper.insert(rm);
            }
        }
    }

    @Override
    public List<String> codesByUserId(Long userId) {
        List<UserRole> urs = userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId));
        if (CollUtil.isEmpty(urs)) {
            return Collections.emptyList();
        }
        List<Long> rids = urs.stream().map(UserRole::getRoleId).collect(Collectors.toList());
        return roleMapper.selectBatchIds(rids).stream()
                .map(Role::getCode).collect(Collectors.toList());
    }
}
