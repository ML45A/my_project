package com.movieticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movieticket.entity.Comment;
import com.movieticket.entity.User;
import com.movieticket.entity.vo.CommentVO;
import com.movieticket.mapper.CommentMapper;
import com.movieticket.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentService {

    private static final Logger log = LoggerFactory.getLogger(CommentService.class);

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private UserMapper userMapper;

    public List<CommentVO> getCommentsByMovieId(Long movieId, int pageNum, int pageSize) {
        Page<Comment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getMovieId, movieId).orderByDesc(Comment::getCreateTime);
        List<Comment> comments = commentMapper.selectPage(page, wrapper).getRecords();
        return enrichComments(comments, false);
    }

    public int getCommentCount(Long movieId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getMovieId, movieId);
        return commentMapper.selectCount(wrapper).intValue();
    }

    public List<CommentVO> getCommentsByCinemaId(Long cinemaId, int pageNum, int pageSize) {
        Page<Comment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getCinemaId, cinemaId).orderByDesc(Comment::getCreateTime);
        List<Comment> comments = commentMapper.selectPage(page, wrapper).getRecords();
        return enrichComments(comments, true);
    }

    public int getCinemaCommentCount(Long cinemaId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getCinemaId, cinemaId);
        return commentMapper.selectCount(wrapper).intValue();
    }

    private List<CommentVO> enrichComments(List<Comment> comments, boolean isCinema) {
        if (comments.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> userIds = comments.stream().map(Comment::getUserId).distinct().toList();
        Map<Long, User> userMap;
        try {
            userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        } catch (Exception e) {
            log.error("批量查询用户信息失败, userIds={}", userIds, e);
            userMap = Collections.emptyMap();
        }

        List<CommentVO> result = new ArrayList<>();
        for (Comment comment : comments) {
            CommentVO vo = new CommentVO();
            vo.setId(comment.getId());
            if (isCinema) {
                vo.setCinemaId(comment.getCinemaId());
            } else {
                vo.setMovieId(comment.getMovieId());
            }
            vo.setUserId(comment.getUserId());
            vo.setContent(comment.getContent());
            vo.setRating(comment.getRating());
            vo.setCreateTime(comment.getCreateTime());

            User user = userMap.get(comment.getUserId());
            if (user != null) {
                vo.setUsername(user.getNickname() != null ? user.getNickname() : user.getUsername());
                vo.setAvatar(user.getAvatar());
            }
            result.add(vo);
        }
        return result;
    }

    public boolean addComment(Comment comment) {
        return commentMapper.insert(comment) > 0;
    }
}