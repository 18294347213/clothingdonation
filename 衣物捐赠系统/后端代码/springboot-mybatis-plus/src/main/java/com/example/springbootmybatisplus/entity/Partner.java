package com.example.springbootmybatisplus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Partner {

    @TableId(type = IdType.AUTO)
    private Integer partnerId;

    private String partnerName;

    private String contactName;


    private String contactPhone;

    private String address;


    // Getters and Setters
}
