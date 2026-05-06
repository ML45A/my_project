var api = require('../../utils/api.js');

Page({
  data: {
    cinemas: []
  },
  
  onLoad: function() {
    this.loadCinemas();
  },
  
  loadCinemas: function() {
    var that = this;
    wx.showLoading({ title: '加载中' });
    api.getCinemaList().then(function(cinemas) {
      that.setData({ cinemas: cinemas });
      wx.hideLoading();
    }).catch(function() {
      wx.hideLoading();
    });
  },
  
  selectCinema: function(e) {
    var id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/cinema-detail/cinema-detail?id=' + id });
  }
});
