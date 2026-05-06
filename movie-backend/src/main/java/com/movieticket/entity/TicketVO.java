package com.movieticket.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TicketVO {
    private Long id;
    private Long userId;
    private Long scheduleId;
    private String seatNumber;
    private Integer status;
    private LocalDateTime createTime;
    
    private String movieName;
    private String cinemaName;
    private LocalDateTime showTime;
    private BigDecimal price;
    private String hall;
}
