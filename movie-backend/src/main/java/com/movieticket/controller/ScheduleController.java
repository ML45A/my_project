package com.movieticket.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movieticket.entity.Hall;
import com.movieticket.entity.Schedule;
import com.movieticket.entity.ScheduleVO;
import com.movieticket.service.ScheduleService;
import com.movieticket.service.TicketService;
import com.movieticket.service.HallService;
import com.movieticket.mapper.HallMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schedules")
@CrossOrigin
public class ScheduleController {
    
    @Autowired
    private ScheduleService scheduleService;
    
    @Autowired
    private TicketService ticketService;
    
    @Autowired
    private HallService hallService;
    
    @Autowired
    private HallMapper hallMapper;
    
    @GetMapping
    public List<ScheduleVO> getSchedules(
            @RequestParam(required = false) Long cinemaId,
            @RequestParam(required = false) Long movieId) {
        return scheduleService.getSchedules(cinemaId, movieId);
    }
    
    @GetMapping("/{id}")
    public ScheduleVO getScheduleById(@PathVariable Long id) {
        return scheduleService.getScheduleById(id);
    }
    
    @GetMapping("/{scheduleId}/seats")
    public List<String> getSoldSeats(@PathVariable Long scheduleId) {
        return ticketService.getSoldSeats(scheduleId);
    }
    
    @PostMapping
    public Map<String, Object> addSchedule(@RequestBody Schedule schedule, HttpServletRequest request) {
        try {
            Long cinemaId = (Long) request.getAttribute("cinemaId");
            String role = (String) request.getAttribute("role");
            
            if (role == null || !"cinema".equals(role)) {
                return Map.of("success", false, "message", "无权限: role=" + role);
            }
            
            if (cinemaId == null) {
                return Map.of("success", false, "message", "无法获取影院信息，请重新登录");
            }
            
            if (schedule.getMovieId() == null || schedule.getHall() == null || schedule.getShowTime() == null) {
                return Map.of("success", false, "message", "请填写完整信息");
            }
            
            schedule.setCinemaId(cinemaId);
            
            if (schedule.getTotalSeats() == null || schedule.getTotalSeats() == 0) {
                LambdaQueryWrapper<Hall> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(Hall::getCinemaId, cinemaId).eq(Hall::getName, schedule.getHall());
                Hall hall = hallMapper.selectOne(wrapper);
                if (hall != null && hall.getSeats() != null) {
                    schedule.setTotalSeats(hall.getSeats());
                } else {
                    schedule.setTotalSeats(100);
                }
            }
            
            scheduleService.addSchedule(schedule);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "服务器错误: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteSchedule(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        
        if (role == null || !"cinema".equals(role)) {
            return Map.of("success", false, "message", "无权限");
        }
        
        scheduleService.deleteSchedule(id);
        return Map.of("success", true);
    }
}
