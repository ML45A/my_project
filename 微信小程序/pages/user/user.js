var api = require('../../utils/api.js');

Page({
  data: {
    userInfo: {},
    wxUserInfo: null,
    isLoggedIn: false
  },
  
  onShow: function() {
    var token = wx.getStorageSync('token');
    var wxUserInfo = wx.getStorageSync('wxUserInfo');
    if (token) {
      this.setData({ 
        isLoggedIn: true,
        wxUserInfo: wxUserInfo
      });
      this.loadUserInfo();
    } else {
      this.setData({ 
        isLoggedIn: false, 
        userInfo: {},
        wxUserInfo: wxUserInfo
      });
    }
  },
  
  loadUserInfo: function() {
    var that = this;
    api.getUserInfo().then(function(info) {
      that.setData({ userInfo: info });
    });
  },
  
  goToLogin: function() {
    wx.navigateTo({ url: '/pages/login/login' });
  },
  
  goToMyTickets: function() {
    wx.navigateTo({ url: '/pages/tickets/tickets' });
  },
  
  updateNickname: function() {
    var that = this;
    wx.showModal({
      title: '修改昵称',
      editable: true,
      placeholderText: '请输入新昵称',
      success: function(res) {
        if (res.confirm && res.content) {
          api.updateNickname(res.content).then(function() {
            wx.showToast({ title: '修改成功', icon: 'success' });
            var wxUserInfo = that.data.wxUserInfo;
            wxUserInfo.nickName = res.content;
            wx.setStorageSync('wxUserInfo', wxUserInfo);
            that.setData({ wxUserInfo: wxUserInfo });
          });
        }
      }
    });
  },
  
  logout: function() {
    var that = this;
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: function(res) {
        if (res.confirm) {
          wx.removeStorageSync('token');
          wx.removeStorageSync('userInfo');
          wx.removeStorageSync('wxUserInfo');
          that.setData({ 
            isLoggedIn: false, 
            userInfo: {},
            wxUserInfo: null
          });
          wx.switchTab({ url: '/pages/index/index' });
        }
      }
    });
  }
});
