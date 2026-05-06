package com.movieticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movieticket.entity.Ticket;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface TicketMapper extends BaseMapper<Ticket> {

    @Select("SELECT COUNT(*) FROM ticket WHERE status = 1")
    int countSoldTickets();

    @Select("SELECT COALESCE(SUM(s.price), 0) FROM ticket t JOIN schedule s ON t.schedule_id = s.id WHERE t.status = 1")
    BigDecimal sumSoldRevenue();

    @Select("SELECT m.name, COALESCE(SUM(s.price), 0) as revenue FROM ticket t " +
            "JOIN schedule s ON t.schedule_id = s.id " +
            "JOIN movie m ON s.movie_id = m.id " +
            "WHERE t.status = 1 " +
            "GROUP BY m.name")
    List<Map<String, Object>> getMovieRevenueStats();
}
