package com.movieticket.controller;

import com.movieticket.entity.Cinema;
import com.movieticket.entity.Movie;
import com.movieticket.entity.User;
import com.movieticket.mapper.CinemaMapper;
import com.movieticket.mapper.MovieMapper;
import com.movieticket.mapper.UserMapper;
import com.movieticket.util.OssUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/file")
@CrossOrigin
public class FileController {

    private static final java.util.Set<String> ALLOWED_IMAGE_TYPES = java.util.Set.of(
        "image/jpeg", "image/png", "image/gif", "image/webp", "image/jpg"
    );
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    @Autowired
    private OssUtil ossUtil;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CinemaMapper cinemaMapper;

    private Map<String, Object> validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Map.of("success", false, "message", "文件为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            return Map.of("success", false, "message", "文件大小不能超过5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            return Map.of("success", false, "message", "仅支持JPG、PNG、GIF、WebP格式的图片");
        }
        return null;
    }

    @PostMapping("/upload/movie/cover")
    public Map<String, Object> uploadMovieCover(@RequestParam("file") MultipartFile file, @RequestParam("movieId") Long movieId) {
        Map<String, Object> validationError = validateFile(file);
        if (validationError != null) return validationError;
        String url = ossUtil.uploadMovieCover(file);
        if (url != null) {
            Movie movie = movieMapper.selectById(movieId);
            if (movie != null) {
                movie.setCoverImage(url);
                movieMapper.updateById(movie);
                return Map.of("success", true, "url", url);
            }
        }
        return Map.of("success", false, "message", "上传失败");
    }

    @PostMapping("/upload/user/avatar")
    public Map<String, Object> uploadUserAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        if (role == null || (!"user".equals(role) && !"admin".equals(role) && !"cinema".equals(role))) {
            return Map.of("success", false, "message", "无权限");
        }

        Map<String, Object> validationError = validateFile(file);
        if (validationError != null) return validationError;

        String url = ossUtil.uploadUserAvatar(file);
        if (url != null) {
            User user = userMapper.selectById(userId);
            if (user != null) {
                user.setAvatar(url);
                userMapper.updateById(user);
                return Map.of("success", true, "url", url);
            }
        }
        return Map.of("success", false, "message", "上传失败");
    }

    @PostMapping("/upload/cinema/avatar")
    public Map<String, Object> uploadCinemaAvatar(@RequestParam("file") MultipartFile file, @RequestParam("cinemaId") Long cinemaId, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");

        if (role == null || !"admin".equals(role)) {
            return Map.of("success", false, "message", "无权限");
        }

        Map<String, Object> validationError = validateFile(file);
        if (validationError != null) return validationError;

        String url = ossUtil.uploadCinemaAvatar(file);
        if (url != null) {
            Cinema cinema = cinemaMapper.selectById(cinemaId);
            if (cinema != null) {
                cinema.setAvatar(url);
                cinemaMapper.updateById(cinema);
                return Map.of("success", true, "url", url);
            }
        }
        return Map.of("success", false, "message", "上传失败");
    }
}
