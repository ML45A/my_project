package com.movieticket.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.movieticket.entity.Movie;
import com.movieticket.mapper.MovieMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movies")
@CrossOrigin
public class MovieController {

    @Autowired
    private MovieMapper movieMapper;

    @GetMapping
    public List<Movie> getMovieList() {
        return movieMapper.selectList(null);
    }

    @GetMapping("/expected")
    public List<Movie> getExpectedMovies() {
        QueryWrapper<Movie> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("want_watch").last("LIMIT 5");
        List<Movie> movies = movieMapper.selectList(wrapper);
        for (Movie movie : movies) {
            movie.setIsPreSale(true);
        }
        return movies;
    }

    @GetMapping("/{id}")
    public Movie getMovieById(@PathVariable Long id) {
        return movieMapper.selectById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> addMovie(@RequestBody Movie movie) {
        movieMapper.insert(movie);
        return Map.of("success", true, "id", movie.getId());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> updateMovie(@PathVariable Long id, @RequestBody Movie movie) {
        movie.setId(id);
        movieMapper.updateById(movie);
        return Map.of("success", true);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> deleteMovie(@PathVariable Long id) {
        movieMapper.deleteById(id);
        return Map.of("success", true);
    }
}
