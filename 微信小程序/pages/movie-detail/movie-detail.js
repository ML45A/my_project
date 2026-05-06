var api = require('../../utils/api.js');

Page({
  data: {
    movie: {},
    cinemas: [],
    schedules: [],
    selectedCinemaId: null,
    defaultPoster: api.DEFAULT_POSTER,
    defaultAvatar: api.DEFAULT_AVATAR,
    isLoggedIn: false,
    comments: [],
    commentContent: '',
    commentRating: 5,
    commentLoading: false
  },
  
  onLoad: function(options) {
    var id = options.id;
    if (id) {
      this.loadMovie(id);
      this.loadCinemas();
      this.loadComments(id);
    }
    this.checkLogin();
  },
  
  checkLogin: function() {
    var token = wx.getStorageSync('token');
    this.setData({ isLoggedIn: !!token });
  },
  
  loadMovie: function(id) {
    var that = this;
    api.getMovieById(id).then(function(movie) {
      that.setData({ movie: movie });
    });
  },
  
  loadCinemas: function() {
    var that = this;
    api.getCinemaList().then(function(cinemas) {
      that.setData({ cinemas: cinemas });
    });
  },
  
  selectCinema: function(e) {
    var cinemaId = e.currentTarget.dataset.id;
    this.setData({ selectedCinemaId: cinemaId, schedules: [] });
    this.loadSchedules(cinemaId);
  },
  
  loadSchedules: function(cinemaId) {
    var that = this;
    var movieId = this.data.movie.id;
    wx.showLoading({ title: '加载场次' });
    api.getSchedules(movieId, cinemaId).then(function(schedules) {
      that.setData({ schedules: schedules });
      wx.hideLoading();
    }).catch(function(err) {
      wx.hideLoading();
    });
  },
  
  loadComments: function(movieId) {
    var that = this;
    api.getMovieComments(movieId, 1, 20).then(function(res) {
      var comments = res.comments || [];
      comments = comments.map(function(c) {
        c.username = c.username || '用户' + c.userId;
        c.avatar = c.avatar || '';
        return c;
      });
      that.setData({ comments: comments });
    });
  },
  
  onCommentInput: function(e) {
    this.setData({ commentContent: e.detail.value });
  },
  
  setRating: function(e) {
    var rating = e.currentTarget.dataset.rating;
    this.setData({ commentRating: rating });
  },
  
  submitComment: function() {
    var that = this;
    var content = this.data.commentContent;
    var rating = this.data.commentRating;
    var movieId = this.data.movie.id;
    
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
      wx.showToast({ title: '请输入评论', icon: 'none' });
      return;
    }
    
    this.setData({ commentLoading: true });
    api.addComment(movieId, content, rating).then(function(res) {
      that.setData({ commentLoading: false, commentContent: '', commentRating: 5 });
      wx.showToast({ title: '评论成功', icon: 'success' });
      that.loadComments(movieId);
    }).catch(function(err) {
      that.setData({ commentLoading: false });
      wx.showToast({ title: err.message || '评论失败', icon: 'none' });
    });
  },
  
  goToLogin: function() {
    wx.navigateTo({ url: '/pages/login/login' });
  },
  
  goToSeat: function(e) {
    var scheduleId = e.currentTarget.dataset.id;
    var token = wx.getStorageSync('token');
    if (!token) {
      wx.showModal({
        title: '提示',
        content: '请先登录后再购票',
        confirmText: '去登录',
        success: function(res) {
          if (res.confirm) {
            wx.navigateTo({ url: '/pages/login/login' });
          }
        }
      });
      return;
    }
    wx.navigateTo({ url: '/pages/seat-select/seat-select?scheduleId=' + scheduleId });
  }
});
