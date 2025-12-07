package com.example.springbootmybatisplus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springbootmybatisplus.common.Result;
import com.example.springbootmybatisplus.entity.Admin;
import com.example.springbootmybatisplus.service.impl.AdminService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // 管理员登录接口（不使用加密）
    @PostMapping("/login")
    public Result login(@RequestBody Admin adminRequest) {
        Admin admin = adminService.getOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, adminRequest.getUsername())
        );

        if (admin == null) {
            return Result.fail("用户名不存在");
        }

        if (!adminRequest.getPassword().equals(admin.getPassword())) {
            return Result.fail("密码错误");
        }

        // 返回字符串类型的消息作为 data
        return Result.success("登录成功", "登录成功");
    }
}
