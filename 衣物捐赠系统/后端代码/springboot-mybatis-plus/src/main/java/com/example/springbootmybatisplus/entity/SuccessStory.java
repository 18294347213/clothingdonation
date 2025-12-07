package com.example.springbootmybatisplus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SuccessStory {
    @TableId(type = IdType.AUTO)
    @JsonProperty("story_id")
    private Long storyId;
    private String title;

    @Column(name = "image_path_1")
    private String imagePath1;
    @Column(name = "image_path_2")
    private String imagePath2;
    @Column(name = "image_path_3")


    private String imagePath3;
    private String content;
    private String address;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("story_time")
    private LocalDateTime storyTime;
    @JsonProperty("people_helped")
    private Integer peopleHelped;

    private Integer quantity;
}
