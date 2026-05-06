var api = require('../../utils/api.js');

var DEFAULT_AVATAR = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI1MCIgZmlsbD0iI2U1ZTVlNSIvPjwvc3ZnPg==';

Page({
  data: {
    cinema: {},
    movies: [],
    schedules: [],
    filteredSchedules: [],
    selectedMovieId: null,
    defaultPoster: api.DEFAULT_POSTER,
    defaultAvatar: DEFAULT_AVATAR,
    isLoggedIn: false,
    comments: [],
    commentContent: '',
    commentRating: 5,
    commentLoading: false
  },
  
  onLoad: function(options) {
    var id = options.id;
    if (id) {
      this.setData({ cinemaId: parseInt(id) });
      this.loadCinema(id);
      this.loadSchedules(id);
      this.loadComments(id);
    }
    this.checkLogin();
  },
  
  checkLogin: function() {
    var token = wx.getStorageSync('token');
    this.setData({ isLoggedIn: !!token });
  },
  
  loadCinema: function(id) {
    var that = this;
    api.getCinemaList().then(function(cinemas) {
      var cinema = null;
      for (var i = 0; i < cinemas.length; i++) {
        if (cinemas[i].id == id) {
          cinema = cinemas[i];
          break;
        }
      }
      that.setData({ cinema: cinema || {} });
    });
  },
  
  loadSchedules: function(cinemaId) {
    var that = this;
    wx.showLoading({ title: '加载中' });
    
    api.getSchedules(null, cinemaId).then(function(schedules) {
      that.setData({ schedules: schedules });
      
      var movieIds = [];
      for (var i = 0; i < schedules.length; i++) {
        if (movieIds.indexOf(schedules[i].movieId) === -1) {
          movieIds.push(schedules[i].movieId);
        }
      }
      
      if (movieIds.length === 0) {
        wx.hideLoading();
        return;
      }
      
      api.getMovieList().then(function(allMovies) {
        var movies = [];
        for (var i = 0; i < allMovies.length; i++) {
          if (movieIds.indexOf(allMovies[i].id) !== -1) {
            movies.push(allMovies[i]);
          }
        }
        that.setData({ movies: movies });
        wx.hideLoading();
      }).catch(function() {
        wx.hideLoading();
      });
    }).catch(function() {
      wx.hideLoading();
    });
  },
  
  loadComments: function(cinemaId) {
    var that = this;
    api.getCinemaComments(cinemaId, 1, 20).then(function(res) {
      var comments = res.comments || [];
      comments = comments.map(function(c) {
        c.username = c.username || '用户' + c.userId;
        return c;
      });
      that.setData({ comments: comments });
    });
  },
  
  selectMovie: function(e) {
    var movieId = e.currentTarget.dataset.id;
    var schedules = this.data.schedules;
    var filtered = [];
    
    for (var i = 0; i < schedules.length; i++) {
      if (schedules[i].movieId == movieId) {
        filtered.push(schedules[i]);
      }
    }
    
    this.setData({ 
      selectedMovieId: movieId,
      filteredSchedules: filtered
    });
  },
  
  onCommentInput: function(e) {
    this.setData({ commentContent: e.detail.value });
  },
  
  setRating: function(e) {
    var rating = e.currentTarget.dataset.rating;
    this.setData({ commentRating: rating });
  },
  
  submitCinemaComment: function() {
    var that = this;
    var content = this.data.commentContent;
    var rating = this.data.commentRating;
    var cinemaId = this.data.cinemaId;
    
    if (!this.data.isLoggedIn) {
      wx.showModal({
        title: '提示',
        content: '请先登录后再发表评论',
        confirmText: '去登录',
        success: function(res) {
          if (res.confirm) {
            wx.navigateTo({ url: '/pages/login/login' });
          }
        }
      });
      return;
    }
    
    if (!content.trim()) {
      wx.showToast({ title: '请输入评价', icon: 'none' });
      return;
    }
    
    this.setData({ commentLoading: true });
    
    api.addComment(null, content, rating, cinemaId).then(function(res) {
      that.setData({ commentLoading: false, commentContent: '', commentRating: 5 });
      wx.showToast({ title: '评价成功', icon: 'success' });
      that.loadComments(cinemaId);
    }).catch(function(err) {
      that.setData({ commentLoading: false });
      wx.showToast({ title: err.message || '评价失败', icon: 'none' });
    });
  },
  
  goToLogin: function() {
    wx.navigateTo({ url: '/pages/login/login' });
  },
  
  goToSeat: function(e) {
    var scheduleId = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/seat-select/seat-select?scheduleId=' + scheduleId });
  }
});
