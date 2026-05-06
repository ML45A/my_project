package com.movieticket.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ScheduleVO {
    private Long id;
    private Long movieId;
    private Long cinemaId;
    private LocalDateTime showTime;
    private BigDecimal price;
    private String hall;
    private Integer totalSeats;
    private String movieName;
    private String cinemaName;
    private String cinemaAvatar;
}
