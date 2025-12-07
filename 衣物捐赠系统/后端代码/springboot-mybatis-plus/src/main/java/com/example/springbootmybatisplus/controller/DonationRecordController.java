package com.example.springbootmybatisplus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springbootmybatisplus.common.Result;
import com.example.springbootmybatisplus.entity.DonationRecord;
import com.example.springbootmybatisplus.entity.RecordStatus;
import com.example.springbootmybatisplus.service.impl.DonationRecordService;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/donation")
public class DonationRecordController {
    private final DonationRecordService donationRecordService;
    public DonationRecordController(DonationRecordService donationRecordService) {
        this.donationRecordService = donationRecordService;
    }

    @PostMapping("/submit")
    public Result<?> submitDonation(@RequestBody DonationRecord donationRecord) {
        System.out.println(donationRecord.getPickupTime());
        System.out.println(donationRecord);
        if (donationRecordService.donate(donationRecord)) {
            return Result.success("捐赠成功");
        }
        return Result.fail("捐赠失败");
    }

    // 用户查找捐赠记录
    @GetMapping("/records/{userId}")
    public Result<List<DonationRecord>> getDonationRecordsByUserId(@PathVariable Integer userId) {
        List<DonationRecord> records = donationRecordService.getDonationRecordsByUserId(userId);
        return Result.success(records);
    }

    // 管理员获取所有捐赠记录（分页）
    @GetMapping("/list")
    public Result list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) RecordStatus status
    ) {
        LambdaQueryWrapper<DonationRecord> queryWrapper = new LambdaQueryWrapper<>();

        // 添加搜索条件
        if (keyword != null &&!keyword.isEmpty()) {
            queryWrapper.like(DonationRecord::getContactName, keyword)
                    .or().like(DonationRecord::getContactPhone, keyword)
                    .or().like(DonationRecord::getPickupAddress, keyword);
        }

        // 添加状态筛选
        if (status != null) {
            queryWrapper.eq(DonationRecord::getStatus, status);
        }

        queryWrapper.orderByDesc(DonationRecord::getRecordId);

        Page<DonationRecord> recordPage = donationRecordService.page(
                new Page<>(page, size),
                queryWrapper
        );

        return Result.success(recordPage);
    }


    // 管理员修改捐赠记录状态（修复版）
    @PutMapping("/{recordId}")
    public Result updateStatus(
            @PathVariable Integer recordId,
            @RequestBody DonationRecord updatedRecord
    ) {
        // 确保只更新状态字段，不影响其他字段
        DonationRecord record = donationRecordService.getById(recordId);
        if (record == null) {
            return Result.fail("记录不存在");
        }

        // 只允许更新状态字段
        if (updatedRecord.getStatus() != null) {
            record.setStatus(updatedRecord.getStatus());
            if (donationRecordService.updateById(record)) {
                return Result.success("状态更新成功");
            }
        }

        return Result.fail("状态更新失败");
    }

    // 新增：获取待处理捐赠数量
    @GetMapping("/pending-count")
    public Result<Long> getPendingDonationCount() {
        LambdaQueryWrapper<DonationRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DonationRecord::getStatus, RecordStatus.PENDING);
        long count = donationRecordService.count(queryWrapper);
        return Result.success(count);
    }


}