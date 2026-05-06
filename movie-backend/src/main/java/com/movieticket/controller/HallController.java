package com.movieticket.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movieticket.entity.Hall;
import com.movieticket.mapper.HallMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/cinema/halls")
@CrossOrigin
public class HallController {
    
    @Autowired
    private HallMapper hallMapper;
    
    @GetMapping
    public List<Map<String, Object>> getHalls(HttpServletRequest request) {
        Long cinemaId = (Long) request.getAttribute("cinemaId");
        
        if (cinemaId == null) {
            return new ArrayList<>();
        }
        
        LambdaQueryWrapper<Hall> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hall::getCinemaId, cinemaId);
        
        List<Hall> halls = hallMapper.selectList(wrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Hall hall : halls) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", hall.getName());
            map.put("seats", hall.getSeats());
            map.put("type", hall.getType());
            map.put("price", hall.getPrice());
            result.add(map);
        }
        
        return result;
    }
    
    @PostMapping
    public Map<String, Object> addHall(@RequestBody Map<String, Object> hallData, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Long cinemaId = (Long) request.getAttribute("cinemaId");
        
        if (role == null || !"cinema".equals(role)) {
            return Map.of("success", false, "message", "无权限");
        }
        
        String name = (String) hallData.get("name");
        Integer seats = hallData.get("seats") != null ? (Integer) hallData.get("seats") : 100;
        String type = (String) hallData.get("type");
        Object priceObj = hallData.get("price");
        BigDecimal price = priceObj != null ? new BigDecimal(priceObj.toString()) : new BigDecimal("50");
        
        if (name == null || name.isEmpty()) {
            return Map.of("success", false, "message", "请输入影厅名称");
        }
        
        LambdaQueryWrapper<Hall> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hall::getCinemaId, cinemaId).eq(Hall::getName, name);
        Hall existing = hallMapper.selectOne(wrapper);
        
        if (existing != null) {
            return Map.of("success", false, "message", "影厅已存在");
        }
        
        Hall hall = new Hall();
        hall.setCinemaId(cinemaId);
        hall.setName(name);
        hall.setSeats(seats);
        hall.setPrice(price);
        if (type != null) {
            hall.setType(type);
        }
        
        hallMapper.insert(hall);
        return Map.of("success", true, "message", "添加成功");
    }
    
    @DeleteMapping("/{name}")
    public Map<String, Object> deleteHall(@PathVariable String name, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Long cinemaId = (Long) request.getAttribute("cinemaId");
        
        if (role == null || !"cinema".equals(role)) {
            return Map.of("success", false, "message", "无权限");
        }
        
        LambdaQueryWrapper<Hall> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hall::getCinemaId, cinemaId).eq(Hall::getName, name);
        Hall hall = hallMapper.selectOne(wrapper);
        
        if (hall != null) {
            hallMapper.deleteById(hall.getId());
            return Map.of("success", true, "message", "删除成功");
        }
        
        return Map.of("success", false, "message", "影厅不存在");
    }
}