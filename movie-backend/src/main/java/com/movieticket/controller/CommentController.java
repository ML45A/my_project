package com.movieticket.controller;

import com.movieticket.entity.Comment;
import com.movieticket.entity.vo.CommentVO;
import com.movieticket.service.CommentService;
import com.movieticket.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/movie/{movieId}")
    public Map<String, Object> getComments(@PathVariable Long movieId, 
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        List<CommentVO> comments = commentService.getCommentsByMovieId(movieId, page, size);
        int total = commentService.getCommentCount(movieId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("comments", comments);
        result.put("total", total);
        return result;
    }
    
    @GetMapping("/cinema/{cinemaId}")
    public Map<String, Object> getCinemaComments(@PathVariable Long cinemaId, 
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        List<CommentVO> comments = commentService.getCommentsByCinemaId(cinemaId, page, size);
        int total = commentService.getCinemaCommentCount(cinemaId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("comments", comments);
        result.put("total", total);
        return result;
    }
    
    @PostMapping
    public Map<String, Object> addComment(@RequestBody Comment comment, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        
        if (role == null || !"user".equals(role)) {
            return Map.of("success", false, "message", "只有普通用户可以评论");
        }
        
        comment.setUserId(userId);
        boolean success = commentService.addComment(comment);
        
        if (success) {
            return Map.of("success", true);
        } else {
            return Map.of("success", false, "message", "评论失败");
        }
    }
}