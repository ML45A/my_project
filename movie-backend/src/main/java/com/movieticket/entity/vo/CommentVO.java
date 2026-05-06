package com.movieticket.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentVO {
    private Long id;
    private Long movieId;
    private Long cinemaId;
    private Long userId;
    private String content;
    private Integer rating;
    private LocalDateTime createTime;
    private String username;
    private String avatar;
}