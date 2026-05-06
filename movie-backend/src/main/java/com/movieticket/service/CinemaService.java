package com.movieticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movieticket.entity.Cinema;
import com.movieticket.mapper.CinemaMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CinemaService {
    
    @Autowired
    private CinemaMapper cinemaMapper;
    
    public List<Cinema> getAllCinemas() {
        return cinemaMapper.selectList(null);
    }
    
    public Cinema getCinemaById(Long id) {
        return cinemaMapper.selectById(id);
    }
}
