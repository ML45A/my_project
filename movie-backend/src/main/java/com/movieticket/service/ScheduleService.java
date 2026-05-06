package com.movieticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movieticket.entity.Cinema;
import com.movieticket.entity.Movie;
import com.movieticket.entity.Schedule;
import com.movieticket.entity.ScheduleVO;
import com.movieticket.mapper.CinemaMapper;
import com.movieticket.mapper.MovieMapper;
import com.movieticket.mapper.ScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private CinemaMapper cinemaMapper;

    public List<ScheduleVO> getSchedules(Long cinemaId, Long movieId) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        if (cinemaId != null) {
            wrapper.eq(Schedule::getCinemaId, cinemaId);
        }
        if (movieId != null) {
            wrapper.eq(Schedule::getMovieId, movieId);
        }

        List<Schedule> schedules = scheduleMapper.selectList(wrapper);
        if (schedules.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> movieIds = schedules.stream().map(Schedule::getMovieId).distinct().toList();
        List<Long> cinemaIds = schedules.stream().map(Schedule::getCinemaId).distinct().toList();

        Map<Long, Movie> movieMap = movieMapper.selectBatchIds(movieIds).stream()
            .collect(Collectors.toMap(Movie::getId, m -> m));
        Map<Long, Cinema> cinemaMap = cinemaMapper.selectBatchIds(cinemaIds).stream()
            .collect(Collectors.toMap(Cinema::getId, c -> c));

        List<ScheduleVO> result = new ArrayList<>();
        for (Schedule schedule : schedules) {
            result.add(convertToVO(schedule, movieMap, cinemaMap));
        }
        return result;
    }

    public ScheduleVO getScheduleById(Long id) {
        Schedule schedule = scheduleMapper.selectById(id);
        if (schedule == null) {
            return null;
        }
        Movie movie = movieMapper.selectById(schedule.getMovieId());
        Cinema cinema = cinemaMapper.selectById(schedule.getCinemaId());
        return convertToVO(schedule, movie, cinema);
    }

    private ScheduleVO convertToVO(Schedule schedule, Map<Long, Movie> movieMap, Map<Long, Cinema> cinemaMap) {
        Movie movie = movieMap.get(schedule.getMovieId());
        Cinema cinema = cinemaMap.get(schedule.getCinemaId());
        return convertToVO(schedule, movie, cinema);
    }

    private ScheduleVO convertToVO(Schedule schedule, Movie movie, Cinema cinema) {
        ScheduleVO vo = new ScheduleVO();
        vo.setId(schedule.getId());
        vo.setMovieId(schedule.getMovieId());
        vo.setCinemaId(schedule.getCinemaId());
        vo.setShowTime(schedule.getShowTime());
        vo.setPrice(schedule.getPrice());
        vo.setHall(schedule.getHall());
        vo.setTotalSeats(schedule.getTotalSeats());
        if (movie != null) {
            vo.setMovieName(movie.getName());
        }
        if (cinema != null) {
            vo.setCinemaName(cinema.getName());
            vo.setCinemaAvatar(cinema.getAvatar());
        }
        return vo;
    }

    public void addSchedule(Schedule schedule) {
        scheduleMapper.insert(schedule);
    }

    public void deleteSchedule(Long id) {
        scheduleMapper.deleteById(id);
    }
}
