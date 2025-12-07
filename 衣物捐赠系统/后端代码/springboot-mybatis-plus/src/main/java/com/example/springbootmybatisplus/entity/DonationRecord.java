package com.example.springbootmybatisplus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Data
public class DonationRecord {
    @TableId(type = IdType.AUTO) // 假设主键是自增的
    private Integer recordId;

    @NotNull(message = "用户 ID 不能为空")
    private Long userId;

    @Min(value = 1, message = "捐赠数量不能小于 1")
    private Integer quantity;

    @NotNull(message = "捐赠物品新旧程度不能为空")
    @TableField("type")
    private DonationType type; // 新旧程度

    @NotNull(message = "捐赠状态不能为空")
    private RecordStatus status = RecordStatus.PENDING;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime pickupTime;

    @NotBlank(message = "取货地址不能为空")
    private String pickupAddress;

    @NotBlank(message = "联系人姓名不能为空")
    private String contactName;

    @NotBlank(message = "联系人电话不能为空")
    private String contactPhone;

    private String notes;
}