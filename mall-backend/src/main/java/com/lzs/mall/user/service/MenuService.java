package com.lzs.mall.user.service;

import com.lzs.mall.user.dto.MenuSaveDTO;
import com.lzs.mall.user.vo.MenuVO;

import java.util.List;

public interface MenuService {

    List<MenuVO> tree();

    Long save(MenuSaveDTO dto);

    void delete(Long id);

    List<MenuVO> menuTreeByUserId(Long userId);

    List<String> permsByUserId(Long userId);

    List<Long> menuIdsByRoleId(Long roleId);
}
