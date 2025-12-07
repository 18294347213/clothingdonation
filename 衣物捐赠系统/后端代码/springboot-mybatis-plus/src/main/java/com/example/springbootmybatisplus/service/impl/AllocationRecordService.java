package com.example.springbootmybatisplus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springbootmybatisplus.entity.AllocationRecord;
import com.example.springbootmybatisplus.entity.DonationRecord;
import com.example.springbootmybatisplus.entity.RecordStatus;
import com.example.springbootmybatisplus.mapper.AllocationRecordMapper;
import com.example.springbootmybatisplus.mapper.DonationRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AllocationRecordService extends ServiceImpl<AllocationRecordMapper, AllocationRecord> {
    private final DonationRecordMapper donationRecordMapper;

    public AllocationRecordService(DonationRecordMapper donationRecordMapper) {
        this.donationRecordMapper = donationRecordMapper;
    }

    // 分配衣物并记录
    @Transactional
    public boolean allocate(AllocationRecord allocation) {
        // 更新捐赠记录状态
        DonationRecord donation = donationRecordMapper.selectById(allocation.getRecordId());
        if (donation != null && donation.getStatus() == RecordStatus.RECEIVED) {
            donation.setStatus(RecordStatus.ASSIGNED);
            donationRecordMapper.updateById(donation);

            // 保存分配记录
            return save(allocation);
        }
        return false;
    }


    public Page<AllocationRecord> getAllocationRecords(int pageNum, int pageSize, String partnerName) {
        LambdaQueryWrapper<AllocationRecord> queryWrapper = new LambdaQueryWrapper<>();
        if (partnerName != null && !partnerName.isEmpty()) {
            queryWrapper.like(AllocationRecord::getPartnerName, partnerName);
        }
        // 这里移除了对orderByDesc(AllocationRecord::getCreateTime)的调用
        return page(new Page<>(pageNum, pageSize), queryWrapper);
    }
}