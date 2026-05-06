package com.movieticket.entity;

import lombok.Data;
import java.util.List;

@Data
public class BuyTicketRequest {
    private Long scheduleId;
    private String seatNumber;
    private List<String> seatNumbers;
}
