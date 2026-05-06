const api = require('../../utils/api.js');

Page({
  data: {
    username: '',
    password: '',
    roles: ['普通用户', '影院管理员'],
    roleIndex: 0
  },
  
  inputUsername(e) {
    this.setData({ username: e.detail.value });
  },
  
  inputPassword(e) {
    this.setData({ password: e.detail.value });
  },
  
  roleChange(e) {
    this.setData({ roleIndex: e.detail.value });
  },
  
  handleRegister() {
    const { username, password, roleIndex } = this.data;
    if (!username || !password) {
      wx.showToast({ title: '请输入用户名和密码', icon: 'none' });
      return;
    }
    
    const role = roleIndex === 0 ? 'user' : 'cinema';
    wx.showLoading({ title: '注册中' });
    api.register(username, password, role).then(res => {
      wx.hideLoading();
      wx.showToast({ title: '注册成功', icon: 'success' });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }).catch(err => {
      wx.hideLoading();
      wx.showToast({ title: err.message || '注册失败', icon: 'none' });
    });
  },
  
  goToLogin() {
    wx.navigateBack();
  }
});
