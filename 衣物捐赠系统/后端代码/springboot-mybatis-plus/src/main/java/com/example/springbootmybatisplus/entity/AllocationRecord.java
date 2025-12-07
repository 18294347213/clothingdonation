package com.example.springbootmybatisplus.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class AllocationRecord {

    @TableId(type = IdType.AUTO) // 修正主键名
    private Integer allocationId;
    private Integer recordId; // 直接存储捐赠记录ID
    private Integer partnerId;
    private String partnerName; // 冗余存储合作伙伴名称，提高查询效率
    private Integer quantity;
    private DonationType type;
}
