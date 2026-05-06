package com.movieticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movieticket.entity.Cinema;
import com.movieticket.entity.Movie;
import com.movieticket.entity.Schedule;
import com.movieticket.entity.Ticket;
import com.movieticket.entity.User;
import com.movieticket.mapper.CinemaMapper;
import com.movieticket.mapper.MovieMapper;
import com.movieticket.mapper.ScheduleMapper;
import com.movieticket.mapper.TicketMapper;
import com.movieticket.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class CinemaUserService {
    
    @Autowired
    private TicketMapper ticketMapper;
    
    @Autowired
    private ScheduleMapper scheduleMapper;
    
    @Autowired
    private MovieMapper movieMapper;
    
    @Autowired
    private CinemaMapper cinemaMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    public Map<String, Object> getBoxOffice(Long cinemaId) {
        LambdaQueryWrapper<Schedule> scheduleWrapper = new LambdaQueryWrapper<>();
        scheduleWrapper.eq(Schedule::getCinemaId, cinemaId);
        List<Schedule> schedules = scheduleMapper.selectList(scheduleWrapper);

        if (schedules == null || schedules.isEmpty()) {
            return Map.of("totalTickets", 0, "totalRevenue", BigDecimal.ZERO);
        }

        List<Long> scheduleIds = schedules.stream().map(Schedule::getId).toList();
        java.util.Map<Long, Schedule> scheduleMap = schedules.stream()
            .collect(java.util.stream.Collectors.toMap(Schedule::getId, s -> s));

        LambdaQueryWrapper<Ticket> ticketWrapper = new LambdaQueryWrapper<>();
        ticketWrapper.in(Ticket::getScheduleId, scheduleIds);
        ticketWrapper.eq(Ticket::getStatus, 1);
        List<Ticket> tickets = ticketMapper.selectList(ticketWrapper);

        int totalTickets = tickets.size();
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Ticket ticket : tickets) {
            Schedule schedule = scheduleMap.get(ticket.getScheduleId());
            if (schedule != null) {
                totalRevenue = totalRevenue.add(schedule.getPrice());
            }
        }

        return Map.of("totalTickets", totalTickets, "totalRevenue", totalRevenue);
    }
    
    public Map<String, Object> getCinemaTickets(Long cinemaId) {
        LambdaQueryWrapper<Schedule> scheduleWrapper = new LambdaQueryWrapper<>();
        scheduleWrapper.eq(Schedule::getCinemaId, cinemaId);
        List<Schedule> schedules = scheduleMapper.selectList(scheduleWrapper);

        List<Long> scheduleIds = schedules.stream().map(Schedule::getId).toList();
        java.util.Map<Long, Schedule> scheduleMap = schedules.stream()
            .collect(java.util.stream.Collectors.toMap(Schedule::getId, s -> s));

        LambdaQueryWrapper<Ticket> ticketWrapper = new LambdaQueryWrapper<>();
        if (!scheduleIds.isEmpty()) {
            ticketWrapper.in(Ticket::getScheduleId, scheduleIds);
        }
        ticketWrapper.orderByDesc(Ticket::getCreateTime);
        List<Ticket> tickets = ticketMapper.selectList(ticketWrapper);

        // Batch load users
        List<Long> userIds = tickets.stream().map(Ticket::getUserId).distinct().toList();
        java.util.Map<Long, User> userMap;
        if (!userIds.isEmpty()) {
            userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(java.util.stream.Collectors.toMap(User::getId, u -> u));
        } else {
            userMap = java.util.Collections.emptyMap();
        }

        // Batch load movies from schedules
        List<Long> movieIds = schedules.stream().map(Schedule::getMovieId).distinct().toList();
        java.util.Map<Long, Movie> movieMap;
        if (!movieIds.isEmpty()) {
            movieMap = movieMapper.selectBatchIds(movieIds).stream()
                .collect(java.util.stream.Collectors.toMap(Movie::getId, m -> m));
        } else {
            movieMap = java.util.Collections.emptyMap();
        }

        Cinema cinema = cinemaMapper.selectById(cinemaId);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Ticket ticket : tickets) {
            Schedule schedule = scheduleMap.get(ticket.getScheduleId());
            if (schedule != null) {
                Map<String, Object> ticketInfo = new HashMap<>();
                ticketInfo.put("id", ticket.getId());
                ticketInfo.put("userId", ticket.getUserId());
                ticketInfo.put("scheduleId", ticket.getScheduleId());
                ticketInfo.put("seatNumber", ticket.getSeatNumber());
                ticketInfo.put("status", ticket.getStatus());
                ticketInfo.put("createTime", ticket.getCreateTime());
                ticketInfo.put("price", schedule.getPrice());
                ticketInfo.put("hall", schedule.getHall());
                ticketInfo.put("showTime", schedule.getShowTime());
                ticketInfo.put("cinemaId", schedule.getCinemaId());

                User user = userMap.get(ticket.getUserId());
                if (user != null) {
                    ticketInfo.put("username", user.getUsername());
                    ticketInfo.put("nickname", user.getNickname());
                    ticketInfo.put("avatar", user.getAvatar());
                }

                Movie movie = movieMap.get(schedule.getMovieId());
                if (movie != null) {
                    ticketInfo.put("movieName", movie.getName());
                }

                if (cinema != null) {
                    ticketInfo.put("cinemaName", cinema.getName());
                }

                result.add(ticketInfo);
            }
        }

        return Map.of("tickets", result);
    }
    
    public List<Map<String, Object>> getRevenueTrend(Long cinemaId) {
        List<Map<String, Object>> trendData = new ArrayList<>();

        LambdaQueryWrapper<Schedule> scheduleWrapper = new LambdaQueryWrapper<>();
        scheduleWrapper.eq(Schedule::getCinemaId, cinemaId);
        List<Schedule> schedules = scheduleMapper.selectList(scheduleWrapper);

        if (schedules == null || schedules.isEmpty()) {
            for (int i = 6; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                trendData.add(Map.of("date", date.toString(), "revenue", 0, "tickets", 0));
            }
            return trendData;
        }

        List<Long> scheduleIds = schedules.stream().map(Schedule::getId).toList();
        java.util.Map<Long, Schedule> scheduleMap = schedules.stream()
            .collect(java.util.stream.Collectors.toMap(Schedule::getId, s -> s));

        LambdaQueryWrapper<Ticket> ticketWrapper = new LambdaQueryWrapper<>();
        ticketWrapper.in(Ticket::getScheduleId, scheduleIds);
        ticketWrapper.eq(Ticket::getStatus, 1);
        List<Ticket> tickets = ticketMapper.selectList(ticketWrapper);

        Map<LocalDate, BigDecimal> revenueByDate = new HashMap<>();
        Map<LocalDate, Integer> ticketsByDate = new HashMap<>();

        for (Ticket ticket : tickets) {
            LocalDate ticketDate = ticket.getCreateTime().toLocalDate();
            Schedule schedule = scheduleMap.get(ticket.getScheduleId());
            if (schedule != null) {
                revenueByDate.merge(ticketDate, schedule.getPrice(), BigDecimal::add);
                ticketsByDate.merge(ticketDate, 1, Integer::sum);
            }
        }

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toString());
            dayData.put("revenue", revenueByDate.getOrDefault(date, BigDecimal.ZERO));
            dayData.put("tickets", ticketsByDate.getOrDefault(date, 0));
            trendData.add(dayData);
        }

        return trendData;
    }
}