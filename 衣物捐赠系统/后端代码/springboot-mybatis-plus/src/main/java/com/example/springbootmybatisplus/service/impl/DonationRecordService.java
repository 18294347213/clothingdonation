package com.example.springbootmybatisplus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springbootmybatisplus.entity.DonationRecord;
//import com.example.springbootmybatisplus.entity.RecordStatus;
import com.example.springbootmybatisplus.entity.RecordStatus;
import com.example.springbootmybatisplus.mapper.DonationRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DonationRecordService extends ServiceImpl<DonationRecordMapper, DonationRecord> {


    private final DonationRecordMapper donationRecordMapper;

    public DonationRecordService(DonationRecordMapper donationRecordMapper) {

        this.donationRecordMapper = donationRecordMapper;
    }


    // 捐赠衣物
    @Transactional
    public boolean donate(DonationRecord donationRecord) {

        return save(donationRecord); // 仅使用 MyBatis Plus 的 save 方法
    }

    //获取个人的捐赠记录
    @Transactional
    public List<DonationRecord> getDonationRecordsByUserId(Integer userId) {
        LambdaQueryWrapper<DonationRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DonationRecord::getUserId, userId);
        return this.list(queryWrapper);
    }
    // 管理员审核捐赠记录
    @Transactional
    public boolean audit(Integer recordId, RecordStatus status) {
        DonationRecord record = getById(recordId);
        if (record != null) {
            record.setStatus(status);
            return updateById(record);
        }
        return false;
    }

    // 分配衣物
    @Transactional
    public boolean allocate(Integer recordId, Integer partnerId) {
        DonationRecord record = getById(recordId);
        if (record != null && record.getStatus() == RecordStatus.RECEIVED) {
            record.setStatus(RecordStatus.ASSIGNED);
            return updateById(record);
        }
        return false;
    }
}
