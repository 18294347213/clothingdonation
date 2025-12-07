package com.example.springbootmybatisplus.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class User {

    @TableId(type = IdType.AUTO)
    private Integer userId;

    @NotBlank(message = "用户名不能为空")
    @Length(min = 3, max = 20, message = "用户名长度应在3到20个字符之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Length(min = 6, max = 10, message = "密码长度应在6到10个字符之间")
    private String password;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "请输入有效的电子邮箱地址")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Length(max = 100, message = "地址长度不能超过100个字符")
    private String address;
    // Getters and Setters
}
