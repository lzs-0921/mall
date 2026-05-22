package com.lzs.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.lzs.mall.common.result.Result;
import com.lzs.mall.user.dto.UserLoginDTO;
import com.lzs.mall.user.dto.UserPasswordDTO;
import com.lzs.mall.user.dto.UserRegisterDTO;
import com.lzs.mall.user.dto.UserUpdateDTO;
import com.lzs.mall.user.service.UserService;
import com.lzs.mall.user.vo.LoginVO;
import com.lzs.mall.user.vo.UserDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "注册")
    @PostMapping("/register")
    public Result<LoginVO> register(@Validated @RequestBody UserRegisterDTO dto) {
        return Result.success(userService.register(dto));
    }

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody UserLoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @Operation(summary = "登出")
    @SaCheckLogin
    @PostMapping("/logout")
    public Result<Void> logout() {
        userService.logout();
        return Result.success();
    }

    @Operation(summary = "当前用户详情")
    @SaCheckLogin
    @GetMapping("/me")
    public Result<UserDetailVO> me() {
        return Result.success(userService.me());
    }

    @Operation(summary = "更新当前用户资料")
    @SaCheckLogin
    @PutMapping("/me")
    public Result<Void> updateProfile(@Validated @RequestBody UserUpdateDTO dto) {
        userService.updateProfile(dto);
        return Result.success();
    }

    @Operation(summary = "修改当前用户密码")
    @SaCheckLogin
    @PutMapping("/me/password")
    public Result<Void> changePassword(@Validated @RequestBody UserPasswordDTO dto) {
        userService.changePassword(dto);
        return Result.success();
    }
}
