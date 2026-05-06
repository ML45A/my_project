package com.movieticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movieticket.entity.*;
import com.movieticket.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class TicketService {

    @Autowired
    private TicketMapper ticketMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private CinemaMapper cinemaMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;
    
    @Transactional
    public Map<String, Object> buyTicket(Long userId, Long scheduleId, String seatNumber) {
        return buyTickets(userId, scheduleId, java.util.Collections.singletonList(seatNumber));
    }

    @Transactional
    public Map<String, Object> buyTickets(Long userId, Long scheduleId, List<String> seatNumbers) {
        if (seatNumbers == null || seatNumbers.isEmpty()) {
            return Map.of("success", false, "message", "请选择座位");
        }

        String lockKey = "lock:schedule:" + scheduleId;
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(locked)) {
            return Map.of("success", false, "message", "系统繁忙，请稍后重试");
        }

        try {
            // Batch query all already-sold seats for this schedule
            LambdaQueryWrapper<Ticket> soldWrapper = new LambdaQueryWrapper<>();
            soldWrapper.eq(Ticket::getScheduleId, scheduleId)
                       .eq(Ticket::getStatus, 1)
                       .in(Ticket::getSeatNumber, seatNumbers);
            List<Ticket> soldTickets = ticketMapper.selectList(soldWrapper);

            if (!soldTickets.isEmpty()) {
                List<String> occupiedSeats = soldTickets.stream()
                    .map(Ticket::getSeatNumber).toList();
                return Map.of("success", false, "message", "座位已被购买: " + String.join(", ", occupiedSeats));
            }

            for (String seatNumber : seatNumbers) {
                Ticket ticket = new Ticket();
                ticket.setUserId(userId);
                ticket.setScheduleId(scheduleId);
                ticket.setSeatNumber(seatNumber);
                ticket.setStatus(1);
                ticketMapper.insert(ticket);
            }
            return Map.of("success", true);
        } finally {
            redisTemplate.delete(lockKey);
        }
    }
    
    @Transactional
    public Map<String, Object> refundTicket(Long userId, Long ticketId) {
        Ticket ticket = ticketMapper.selectById(ticketId);
        
        if (ticket == null) {
            return Map.of("success", false, "message", "票不存在或无权操作");
        }
        
        if (!ticket.getUserId().equals(userId)) {
            return Map.of("success", false, "message", "票不存在或无权操作");
        }
        
        if (ticket.getStatus() == 0) {
            return Map.of("success", false, "message", "票已退过");
        }
        
        ticket.setStatus(0);
        ticketMapper.updateById(ticket);
        return Map.of("success", true);
    }
    
    private List<TicketVO> enrichTicketsWithDetails(List<Ticket> tickets) {
        if (tickets.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> scheduleIds = tickets.stream().map(Ticket::getScheduleId).distinct().toList();
        List<Schedule> schedules = scheduleMapper.selectBatchIds(scheduleIds);
        java.util.Map<Long, Schedule> scheduleMap = schedules.stream()
            .collect(java.util.stream.Collectors.toMap(Schedule::getId, s -> s));

        List<Long> movieIds = schedules.stream().map(Schedule::getMovieId).distinct().toList();
        List<Long> cinemaIds = schedules.stream().map(Schedule::getCinemaId).distinct().toList();

        java.util.Map<Long, Movie> movieMap;
        if (!movieIds.isEmpty()) {
            movieMap = movieMapper.selectBatchIds(movieIds).stream()
                .collect(java.util.stream.Collectors.toMap(Movie::getId, m -> m));
        } else {
            movieMap = java.util.Collections.emptyMap();
        }

        java.util.Map<Long, Cinema> cinemaMap;
        if (!cinemaIds.isEmpty()) {
            cinemaMap = cinemaMapper.selectBatchIds(cinemaIds).stream()
                .collect(java.util.stream.Collectors.toMap(Cinema::getId, c -> c));
        } else {
            cinemaMap = java.util.Collections.emptyMap();
        }

        List<TicketVO> result = new ArrayList<>();
        for (Ticket ticket : tickets) {
            TicketVO vo = new TicketVO();
            vo.setId(ticket.getId());
            vo.setUserId(ticket.getUserId());
            vo.setScheduleId(ticket.getScheduleId());
            vo.setSeatNumber(ticket.getSeatNumber());
            vo.setStatus(ticket.getStatus());
            vo.setCreateTime(ticket.getCreateTime());

            Schedule schedule = scheduleMap.get(ticket.getScheduleId());
            if (schedule != null) {
                vo.setShowTime(schedule.getShowTime());
                vo.setPrice(schedule.getPrice());
                vo.setHall(schedule.getHall());

                Movie movie = movieMap.get(schedule.getMovieId());
                if (movie != null) {
                    vo.setMovieName(movie.getName());
                }

                Cinema cinema = cinemaMap.get(schedule.getCinemaId());
                if (cinema != null) {
                    vo.setCinemaName(cinema.getName());
                }
            }

            result.add(vo);
        }

        return result;
    }

    public List<TicketVO> getUserTickets(Long userId) {
        LambdaQueryWrapper<Ticket> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ticket::getUserId, userId);
        wrapper.orderByDesc(Ticket::getCreateTime);
        List<Ticket> tickets = ticketMapper.selectList(wrapper);
        return enrichTicketsWithDetails(tickets);
    }

    public List<TicketVO> getAllTickets() {
        List<Ticket> tickets = ticketMapper.selectList(null);
        return enrichTicketsWithDetails(tickets);
    }
    
    public List<String> getSoldSeats(Long scheduleId) {
        LambdaQueryWrapper<Ticket> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ticket::getScheduleId, scheduleId)
               .eq(Ticket::getStatus, 1);
        List<Ticket> tickets = ticketMapper.selectList(wrapper);
        List<String> seats = new ArrayList<>();
        for (Ticket ticket : tickets) {
            seats.add(ticket.getSeatNumber());
        }
        return seats;
    }
}
