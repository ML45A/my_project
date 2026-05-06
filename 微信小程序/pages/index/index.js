var api = require('../../utils/api.js');

Page({
  data: {
    movies: [],
    expectedMovies: [],
    cinemas: [],
    defaultPoster: api.DEFAULT_POSTER,
    searchKey: '',
    searchResults: [],
    isSearching: false
  },
  
  onLoad: function() {
    this.loadMovies();
    this.loadCinemas();
  },
  
  onShow: function() {
    this.loadMovies();
  },
  
  onSearchInput: function(e) {
    var key = e.detail.value;
    this.setData({ searchKey: key });
  },
  
  onSearch: function() {
    var key = this.data.searchKey;
    if (!key) {
      wx.showToast({ title: '请输入电影名', icon: 'none' });
      return;
    }
    this.setData({ isSearching: true });
    var that = this;
    var allMovies = this.data.movies.concat(this.data.expectedMovies);
    var results = allMovies.filter(function(m) {
      return m.name.indexOf(key) !== -1;
    });
    this.setData({ searchResults: results, isSearching: false });
  },
  
  loadMovies: function() {
    wx.showLoading({ title: '加载中' });
    var that = this;
    Promise.all([
      api.getMovieList(),
      api.getExpectedMovies()
    ]).then(function(res) {
      var movies = res[0] || [];
      var expected = res[1] || [];
      that.setData({
        movies: movies,
        expectedMovies: expected
      });
      wx.hideLoading();
    }).catch(function() {
      wx.hideLoading();
    });
  },
  
  loadCinemas: function() {
    var that = this;
    api.getCinemaList().then(function(cinemas) {
      that.setData({ cinemas: cinemas.slice(0, 3) });
    });
  },
  
  goToDetail: function(e) {
    var id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/movie-detail/movie-detail?id=' + id });
  },
  
  goToCinema: function(e) {
    var id = e.currentTarget.dataset.id;
    if (id) {
      wx.navigateTo({ url: '/pages/cinema-detail/cinema-detail?id=' + id });
    } else {
      wx.switchTab({ url: '/pages/cinema/cinema' });
    }
  }
});
