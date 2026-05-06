package com.movieticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movieticket.entity.Hall;
import com.movieticket.mapper.HallMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HallService {
    
    @Autowired
    private HallMapper hallMapper;
    
    public List<Hall> getHallsByCinemaId(Long cinemaId) {
        LambdaQueryWrapper<Hall> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hall::getCinemaId, cinemaId);
        return hallMapper.selectList(wrapper);
    }
    
    public boolean addHall(Hall hall) {
        return hallMapper.insert(hall) > 0;
    }
    
    public boolean updateHall(Hall hall) {
        return hallMapper.updateById(hall) > 0;
    }
    
    public boolean deleteHall(Long id) {
        return hallMapper.deleteById(id) > 0;
    }
}