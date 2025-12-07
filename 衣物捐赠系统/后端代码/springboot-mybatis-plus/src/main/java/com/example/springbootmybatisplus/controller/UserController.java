package com.example.springbootmybatisplus.controller;

import com.example.springbootmybatisplus.common.Result;
import com.example.springbootmybatisplus.entity.User;
import com.example.springbootmybatisplus.service.impl.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 用户注册
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        if (userService.register(user)) {
            return Result.success("注册成功");
        }
        return Result.fail("注册失败");
    }

    // 用户登录
    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        User dbUser = userService.login(user.getUsername(), user.getPassword());
        if (dbUser != null) {
            return Result.success(dbUser);
        }
        return Result.fail("用户名或密码错误");
    }

    // 用户查看自己的捐赠记录
    @GetMapping("/donations")
    public Result getDonations(@RequestParam Integer userId) {
        return Result.success(userService.getDonationsByUserId(userId));
    }

    // 获取用户信息
    @GetMapping("/info")
    public Result getUserInfo(@RequestParam Integer userId) {
        User user = userService.getUserById(userId);
        if (user != null) {
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.fail("用户不存在");
    }

    // 更新用户信息
    @PutMapping("/update")
    public Result updateUser(@RequestBody User user) {
        if (userService.updateUser(user)) {
            return Result.success("更新成功");
        }
        return Result.fail("更新失败");
    }
}
