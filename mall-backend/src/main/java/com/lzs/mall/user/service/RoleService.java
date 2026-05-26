package com.lzs.mall.user.service;

import com.lzs.mall.user.dto.RoleMenuAssignDTO;
import com.lzs.mall.user.dto.RoleSaveDTO;
import com.lzs.mall.user.vo.RoleVO;

import java.util.List;

public interface RoleService {

    List<RoleVO> list();

    Long save(RoleSaveDTO dto);

    void delete(Long id);

    void assignMenus(RoleMenuAssignDTO dto);

    List<String> codesByUserId(Long userId);
}
