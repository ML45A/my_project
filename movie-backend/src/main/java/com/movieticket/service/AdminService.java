package com.movieticket.service;

import com.movieticket.entity.Cinema;
import com.movieticket.mapper.CinemaMapper;
import com.movieticket.mapper.TicketMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class AdminService {

    @Autowired
    private TicketMapper ticketMapper;

    @Autowired
    private CinemaMapper cinemaMapper;

    public Map<String, Object> getBoxOffice() {
        int totalTickets = ticketMapper.countSoldTickets();
        BigDecimal totalRevenue = ticketMapper.sumSoldRevenue();
        List<Map<String, Object>> movieStats = ticketMapper.getMovieRevenueStats();

        Map<String, BigDecimal> movieRevenue = new LinkedHashMap<>();
        for (Map<String, Object> stat : movieStats) {
            String name = (String) stat.get("name");
            BigDecimal revenue = (BigDecimal) stat.get("revenue");
            if (name != null && revenue != null) {
                movieRevenue.put(name, revenue);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalTickets", totalTickets);
        result.put("totalRevenue", totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        result.put("movieRevenue", movieRevenue);
        return result;
    }
    
    public List<Cinema> getAllCinemas() {
        return cinemaMapper.selectList(null);
    }
}
