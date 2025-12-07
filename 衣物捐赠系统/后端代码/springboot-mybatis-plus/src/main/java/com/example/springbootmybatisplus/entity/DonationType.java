package com.example.springbootmybatisplus.entity;

import lombok.Getter;

@Getter
public enum DonationType {
        NEW("全新"),
        ALMOST_NEW("几乎全新"),
        LIGHTLY_USED("轻微使用"),
        NORMALLY_USED("正常使用"),
        NOTICEABLY_WORN("磨损明显");

        private final String label;

    DonationType(String label) {
        this.label = label;
    }

}

