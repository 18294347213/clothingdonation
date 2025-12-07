package com.example.springbootmybatisplus.entity;

import lombok.Getter;

@Getter
public enum RecordStatus {
    PENDING("待处理"),     // 待处理
    RECEIVED("已接收"),    // 已接收
    REJECTED("已拒绝"),    // 已拒绝
    ASSIGNED("已分配");    // 已分配

    private final String label;

    RecordStatus(String label) {
        this.label = label;
    }

}