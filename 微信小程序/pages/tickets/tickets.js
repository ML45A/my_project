const api = require('../../utils/api.js');

Page({
  data: {
    tickets: []
  },
  
  onShow() {
    this.loadTickets();
  },
  
  loadTickets() {
    wx.showLoading({ title: '加载中' });
    api.getMyTickets().then(tickets => {
      this.setData({ tickets });
      wx.hideLoading();
    }).catch(err => {
      wx.hideLoading();
      wx.showToast({ title: '加载失败', icon: 'none' });
    });
  },
  
  refundTicket(e) {
    const ticketId = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定要退票吗？',
      success: (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '退票中' });
          api.refundTicket(ticketId).then(() => {
            wx.hideLoading();
            wx.showToast({ title: '退票成功', icon: 'success' });
            this.loadTickets();
          }).catch(err => {
            wx.hideLoading();
            wx.showToast({ title: err.message || '退票失败', icon: 'none' });
          });
        }
      }
    });
  }
});
