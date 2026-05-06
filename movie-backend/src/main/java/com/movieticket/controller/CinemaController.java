package com.movieticket.controller;

import com.movieticket.entity.Cinema;
import com.movieticket.service.CinemaService;
import com.movieticket.service.CinemaUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cinema")
@CrossOrigin
public class CinemaController {
    
    @Autowired
    private CinemaUserService cinemaUserService;
    
    @Autowired
    private CinemaService cinemaService;
    
    @GetMapping("/list")
    public List<Cinema> getCinemaList() {
        return cinemaService.getAllCinemas();
    }
    
    @GetMapping("/boxoffice")
    public Map<String, Object> getBoxOffice(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Long cinemaId = (Long) request.getAttribute("cinemaId");
        
        if (role == null || !"cinema".equals(role)) {
            return Map.of("success", false, "message", "无权限");
        }
        
        return cinemaUserService.getBoxOffice(cinemaId);
    }

    @GetMapping("/tickets")
    public Map<String, Object> getCinemaTickets(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Long cinemaId = (Long) request.getAttribute("cinemaId");
        
        if (role == null || !"cinema".equals(role)) {
            return Map.of("success", false, "message", "无权限");
        }
        
        return cinemaUserService.getCinemaTickets(cinemaId);
    }
    
    @GetMapping("/trend")
    public List<Map<String, Object>> getRevenueTrend(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Long cinemaId = (Long) request.getAttribute("cinemaId");
        
        if (role == null || !"cinema".equals(role)) {
            return List.of();
        }
        
        return cinemaUserService.getRevenueTrend(cinemaId);
    }
}
