package com.example.springbootmybatisplus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springbootmybatisplus.common.Result;
import com.example.springbootmybatisplus.entity.AllocationRecord;
import com.example.springbootmybatisplus.entity.DonationRecord;
import com.example.springbootmybatisplus.entity.RecordStatus;
import com.example.springbootmybatisplus.service.impl.AllocationRecordService;
import com.example.springbootmybatisplus.service.impl.DonationRecordService;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/api/admin/allocation")
public class AllocationRecordController {
    private final AllocationRecordService allocationRecordService;

    // 注入捐赠记录服务
    private final DonationRecordService donationRecordService;

    @Autowired
    public AllocationRecordController(
            AllocationRecordService allocationRecordService,
            DonationRecordService donationRecordService
    ) {
        this.allocationRecordService = allocationRecordService;
        this.donationRecordService = donationRecordService;
    }

    // 管理员分配衣物
    @PostMapping("/allocate") // 添加@RequestMapping注解
    @Transactional
    public Result allocate(@RequestBody AllocationRecord allocation) { // 返回Result类型
        // 1. 检查捐赠记录是否存在且状态为已接收
        DonationRecord donationRecord = donationRecordService.getById(allocation.getRecordId());
        if (donationRecord == null || donationRecord.getStatus() != RecordStatus.RECEIVED) {
            return Result.fail("捐赠记录不存在或状态不是已接收");
        }

        // 2. 更新捐赠记录状态为已分配
        donationRecord.setStatus(RecordStatus.ASSIGNED);
        boolean updateResult = donationRecordService.updateById(donationRecord);

        // 3. 插入分配记录
        if (updateResult) {
            // 保存分配记录
            if (allocationRecordService.save(allocation)) {
                return Result.success("分配成功");
            }
        }

        return Result.fail("分配失败");
    }

    // 查看分配记录（分页）
    @GetMapping("/list")
    public Result getAllocations(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String partnerName
    ) {
        Page<AllocationRecord> page = allocationRecordService.getAllocationRecords(pageNum, pageSize, partnerName);
        return Result.success(page);
    }

    // 物理删除分配记录
    @DeleteMapping("/{allocationId}")
    public Result deleteAllocation(@PathVariable Integer allocationId) {
        // 检查记录是否存在
        boolean exists = allocationRecordService.lambdaQuery()
                .eq(AllocationRecord::getAllocationId, allocationId)
                .exists();

        if (!exists) {
            return Result.fail("分配记录不存在");
        }

        // 执行物理删除
        boolean deleteResult = allocationRecordService.removeById(allocationId);

        if (deleteResult) {
            return Result.success("删除成功");
        }
        return Result.fail("删除失败");

    }

}