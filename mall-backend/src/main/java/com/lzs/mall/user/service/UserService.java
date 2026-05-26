package com.lzs.mall.user.service;

import com.lzs.mall.user.dto.UserLoginDTO;
import com.lzs.mall.user.dto.UserPasswordDTO;
import com.lzs.mall.user.dto.UserQueryDTO;
import com.lzs.mall.user.dto.UserRegisterDTO;
import com.lzs.mall.user.dto.UserRoleAssignDTO;
import com.lzs.mall.user.dto.UserUpdateDTO;
import com.lzs.mall.common.result.PageVO;
import com.lzs.mall.user.vo.LoginVO;
import com.lzs.mall.user.vo.UserDetailVO;
import com.lzs.mall.user.vo.UserVO;

public interface UserService {

    LoginVO register(UserRegisterDTO dto);

    LoginVO login(UserLoginDTO dto);

    void logout();

    UserDetailVO me();

    void updateProfile(UserUpdateDTO dto);

    void changePassword(UserPasswordDTO dto);

    PageVO<UserVO> page(UserQueryDTO query);

    void changeStatus(Long userId, Integer status);

    void assignRoles(UserRoleAssignDTO dto);
}
