package com.movieticket.controller;

import com.movieticket.entity.BuyTicketRequest;
import com.movieticket.entity.TicketVO;
import com.movieticket.entity.User;
import com.movieticket.mapper.UserMapper;
import com.movieticket.service.TicketService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {
    
    @Autowired
    private TicketService ticketService;

    @Autowired
    private UserMapper userMapper;
    
    @GetMapping("/info")
    public Map<String, Object> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userMapper.selectById(userId);
        if (user != null) {
            return Map.of(
                "success", true,
                "id", user.getId(),
                "username", user.getUsername(),
                "nickname", user.getNickname() != null ? user.getNickname() : "",
                "role", user.getRole(),
                "avatar", user.getAvatar() != null ? user.getAvatar() : ""
            );
        }
        return Map.of("success", false, "message", "用户不存在");
    }

    @PutMapping("/nickname")
    public Map<String, Object> updateNickname(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        
        if (role == null || !"user".equals(role)) {
            return Map.of("success", false, "message", "只有普通用户可以修改昵称");
        }
        
        String nickname = body.get("nickname");
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setNickname(nickname);
            userMapper.updateById(user);
            return Map.of("success", true);
        }
        return Map.of("success", false, "message", "用户不存在");
    }

    @PostMapping("/avatar")
    public Map<String, Object> updateAvatar(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        if (role == null || (!"user".equals(role) && !"admin".equals(role))) {
            return Map.of("success", false, "message", "无权限");
        }

        String avatar = body.get("avatar");
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setAvatar(avatar);
            userMapper.updateById(user);
            return Map.of("success", true);
        }
        return Map.of("success", false, "message", "用户不存在");
    }
    
    @PostMapping("/ticket")
    public Map<String, Object> buyTicket(@RequestBody BuyTicketRequest request, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        String role = (String) httpRequest.getAttribute("role");
        
        if (role == null || !"user".equals(role)) {
            return Map.of("success", false, "message", "无权限");
        }
        
        return ticketService.buyTicket(userId, request.getScheduleId(), request.getSeatNumber());
    }

    @PostMapping("/tickets/batch")
    public Map<String, Object> buyTickets(@RequestBody BuyTicketRequest request, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        String role = (String) httpRequest.getAttribute("role");

        if (role == null || !"user".equals(role)) {
            return Map.of("success", false, "message", "无权限");
        }

        return ticketService.buyTickets(userId, request.getScheduleId(), request.getSeatNumbers());
    }
    
    @DeleteMapping("/ticket/{ticketId}")
    public Map<String, Object> refundTicket(@PathVariable Long ticketId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        
        if (role == null || !"user".equals(role)) {
            return Map.of("success", false, "message", "无权限");
        }
        
        return ticketService.refundTicket(userId, ticketId);
    }
    
    @GetMapping("/tickets")
    public List<TicketVO> getMyTickets(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        
        if (role == null || !"user".equals(role)) {
            return List.of();
        }
        
        return ticketService.getUserTickets(userId);
    }
}
