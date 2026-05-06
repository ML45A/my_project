var api = require('../../utils/api.js');

function generateUUID() {
  return 'xxxxxxxx'.replace(/[x]/g, function(c) {
    var r = Math.random() * 16 | 0;
    var v = c === 'x' ? r : (r & 0x3 | 0x8);
    return v.toString(16);
  });
}

function getStoredUserId() {
  var userId = wx.getStorageSync('wx_user_id');
  if (!userId) {
    userId = generateUUID();
    wx.setStorageSync('wx_user_id', userId);
  }
  return userId;
}

Page({
  data: {
    wxUserInfo: null
  },
  
  onLoad: function() {
  },
  
  onShow: function() {
  },
  
  wechatLogin: function() {
    var that = this;
    wx.showLoading({ title: '登录中' });
    
    wx.getUserProfile({
      desc: '用于完善用户资料',
      success: function(res) {
        var userInfo = res.userInfo;
        that.setData({ wxUserInfo: userInfo });
        
        var userId = getStoredUserId();
        that.registerOrLogin(userInfo, userId);
      },
      fail: function(err) {
        wx.hideLoading();
        
        if (err.errMsg && err.errMsg.indexOf('auth deny') !== -1) {
          wx.showModal({
            title: '授权失败',
            content: '您拒绝了授权，将以游客身份进入',
            success: function(res) {
              if (res.confirm) {
                wx.switchTab({ url: '/pages/index/index' });
              }
            }
          });
        } else if (err.errMsg && err.errMsg.indexOf('fail') !== -1) {
          wx.showModal({
            title: '授权失败',
            content: '微信版本过低或未正确配置，是否以游客身份进入？',
            success: function(res) {
              if (res.confirm) {
                wx.switchTab({ url: '/pages/index/index' });
              }
            }
          });
        } else {
          wx.showToast({ title: '授权失败', icon: 'none' });
        }
      }
    });
  },
  
  registerOrLogin: function(userInfo, userId) {
    var that = this;
    
    var username = 'wx_' + userId;
    var password = 'wx_' + userId + '_pwd';
    
    api.register(username, password, 'user', null).then(function(res) {
      that.doLogin(username, password, userInfo);
    }).catch(function(err) {
      if (err.success === false && err.message && err.message.indexOf('用户名已存在') !== -1) {
        that.doLogin(username, password, userInfo);
      } else if (err.success === false && err.message && (err.message.indexOf('duplicate') !== -1 || err.message.indexOf('唯一') !== -1)) {
        var altUsername = 'wx_' + userId + '_' + Math.floor(Math.random() * 1000);
        api.register(altUsername, password, 'user', null).then(function(res2) {
          that.doLogin(altUsername, password, userInfo);
        }).catch(function(err2) {
          that.doLogin(username, password, userInfo);
        });
      } else {
        that.doLogin(username, password, userInfo);
      }
    });
  },
  
  doLogin: function(username, password, userInfo) {
    var that = this;
    
    api.login(username, password).then(function(res) {
      wx.hideLoading();
      wx.setStorageSync('token', res.token);
      wx.setStorageSync('userInfo', res.user);
      wx.setStorageSync('wxUserInfo', userInfo);
      
      if (userInfo && userInfo.avatarUrl) {
        api.updateAvatar(userInfo.avatarUrl);
      }
      
      wx.showToast({ title: '登录成功', icon: 'success' });
      setTimeout(function() {
        wx.switchTab({ url: '/pages/user/user' });
      }, 1500);
    }).catch(function(err) {
      wx.hideLoading();
      wx.showToast({ title: err.message || '登录失败', icon: 'none' });
    });
  },
  
  enterAsGuest: function() {
    var pages = getCurrentPages();
    if (pages.length > 1) {
      wx.navigateBack({ delta: 1 });
    } else {
      wx.switchTab({ url: '/pages/index/index' });
    }
  }
});
