package com.example.springbootmybatisplus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springbootmybatisplus.entity.DonationRecord;
import com.example.springbootmybatisplus.entity.User;
import com.example.springbootmybatisplus.mapper.DonationRecordMapper;
import com.example.springbootmybatisplus.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final DonationRecordMapper donationRecordMapper;

    public UserService(DonationRecordMapper donationRecordMapper) {
        this.donationRecordMapper = donationRecordMapper;
    }

    // 用户注册（密码加密）
    public boolean register(User user) {
        // 检查用户名是否存在
        if (getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername())) != null) {
            return false; // 用户名已存在
        }

        // 检查邮箱是否存在
        if (getOne(new LambdaQueryWrapper<User>().eq(User::getEmail, user.getEmail())) != null) {
            return false; // 邮箱已存在
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return save(user);
    }

    // 用户登录
    public User login(String username, String password) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    // 获取用户捐赠记录
    public List<DonationRecord> getDonationsByUserId(Integer userId) {
        return donationRecordMapper.selectList(
                new LambdaQueryWrapper<DonationRecord>().eq(DonationRecord::getUserId, userId)
        );
    }

    // 更新用户信息
    public boolean updateUser(User user) {
        User existingUser = getById(user.getUserId());
        if (existingUser == null) {
            return false;
        }

        // 只更新用户传递的字段，保留未传递字段的原有值
        if (user.getEmail() != null) {
            existingUser.setEmail(user.getEmail());
        }
        if (user.getPhone() != null) {
            existingUser.setPhone(user.getPhone());
        }
        if (user.getAddress() != null) {
            existingUser.setAddress(user.getAddress());
        }

        // 处理密码更新
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        return updateById(existingUser);
    }

    // 获取用户信息
    public User getUserById(Integer userId) {
        return getById(userId);
    }
}
