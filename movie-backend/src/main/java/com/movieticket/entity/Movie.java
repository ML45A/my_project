package com.movieticket.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("movie")
public class Movie {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer duration;
    private String description;
    @TableField("cover_image")
    private String coverImage;
    private String actors;
    private Integer wantWatch;
    private Integer status;
    @TableField(exist = false)
    private Boolean isPreSale;
    @TableField(exist = false)
    private String poster;
}
