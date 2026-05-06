package com.movieticket.controller;

import com.movieticket.entity.Cinema;
import com.movieticket.entity.TicketVO;
import com.movieticket.service.AdminService;
import com.movieticket.service.TicketService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private TicketService ticketService;
    
    @GetMapping("/boxoffice")
    public Map<String, Object> getBoxOffice(HttpServletRequest request) {
        return adminService.getBoxOffice();
    }
    
    @GetMapping("/cinemas")
    public List<Cinema> getCinemas(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (role == null || !"admin".equals(role)) {
            return List.of();
        }
        return adminService.getAllCinemas();
    }
    
    @GetMapping("/tickets")
    public List<TicketVO> getAllTickets(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (role == null || !"admin".equals(role)) {
            return List.of();
        }
        return ticketService.getAllTickets();
    }
}
