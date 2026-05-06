var api = require('../../utils/api.js');

function getSeatNum(row, col) {
  var rowLetter = String.fromCharCode(65 + row);
  return rowLetter + (col + 1);
}

Page({
  data: {
    seats: [],
    selectedSeats: [],
    totalPrice: 0,
    scheduleId: null,
    schedulePrice: 0,
    totalSeats: 100,
    hallName: ''
  },
  
  onLoad: function(options) {
    var scheduleId = options.scheduleId;
    if (scheduleId) {
      this.setData({ scheduleId: parseInt(scheduleId) });
      this.loadSchedule(scheduleId);
      this.loadSeats(scheduleId);
    }
  },
  
  loadSchedule: function(scheduleId) {
    var that = this;
    api.getScheduleById(scheduleId).then(function(schedule) {
      if (schedule) {
        that.setData({ 
          schedulePrice: schedule.price,
          totalSeats: schedule.totalSeats || 100,
          hallName: schedule.hall || ''
        });
      }
    });
  },
  
  loadSeats: function(scheduleId) {
    var that = this;
    wx.showLoading({ title: '加载座位' });
    
    wx.request({
      url: api.API_BASE + '/schedules/' + scheduleId + '/seats',
      method: 'GET',
      header: {
        'Content-Type': 'application/json'
      },
      success: function(res) {
        wx.hideLoading();
        
        if (res.statusCode === 200 && res.data) {
          var soldSeats = [];
          if (Array.isArray(res.data)) {
            soldSeats = res.data;
          } else if (res.data.data) {
            soldSeats = res.data.data;
          }
          
          var totalSeats = that.data.totalSeats || 100;
          var cols = 10;
          var seats = [];
          for (var i = 0; i < Math.ceil(totalSeats / cols); i++) {
            var row = [];
            for (var j = 0; j < cols; j++) {
              if (i * cols + j >= totalSeats) {
                row.push(-1);
              } else {
                var seatNum = getSeatNum(i, j);
                var isSold = soldSeats.indexOf(seatNum) !== -1;
                row.push(isSold ? 1 : 0);
              }
            }
            seats.push(row);
          }
          that.setData({ seats: seats });
        } else {
          that.initEmptySeats();
        }
      },
      fail: function(err) {
        wx.hideLoading();
        that.initEmptySeats();
      }
    });
  },
  
  initEmptySeats: function() {
    var seats = [];
    for (var i = 0; i < SEAT_ROWS; i++) {
      var row = [];
      for (var j = 0; j < SEAT_COLS; j++) {
        row.push(0);
      }
      seats.push(row);
    }
    this.setData({ seats: seats });
  },
  
  selectSeat: function(e) {
    var row = e.currentTarget.dataset.row;
    var col = e.currentTarget.dataset.col;
    
    var seats = this.data.seats;
    if (seats[row][col] === 1) {
      wx.showToast({ title: '该座位已售', icon: 'none' });
      return;
    }
    
    if (seats[row][col] === 2) {
      seats[row][col] = 0;
    } else {
      seats[row][col] = 2;
    }
    
    var selectedSeats = [];
    for (var i = 0; i < seats.length; i++) {
      for (var j = 0; j < seats[i].length; j++) {
        if (seats[i][j] === 2) {
          selectedSeats.push(getSeatNum(i, j));
        }
      }
    }
    
    this.setData({
      seats: seats,
      selectedSeats: selectedSeats,
      totalPrice: selectedSeats.length * this.data.schedulePrice
    });
  },
  
  buyTicket: function() {
    var token = wx.getStorageSync('token');
    if (!token) {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }
    
    var selectedSeats = this.data.selectedSeats;
    var scheduleId = this.data.scheduleId;
    if (selectedSeats.length === 0) {
      wx.showToast({ title: '请选择座位', icon: 'none' });
      return;
    }
    
    wx.showLoading({ title: '购票中' });
    var that = this;
    
    if (selectedSeats.length === 1) {
      var seatNumber = selectedSeats[0];
      api.buyTicket(scheduleId, seatNumber).then(function(res) {
        wx.hideLoading();
        wx.showToast({ title: '购票成功', icon: 'success' });
        setTimeout(function() {
          wx.switchTab({ url: '/pages/tickets/tickets' });
        }, 1500);
      }).catch(function(err) {
        wx.hideLoading();
        if (err.code === 401) {
          wx.showModal({
            title: '提示',
            content: '登录已过期，请重新登录',
            success: function(res) {
              if (res.confirm) {
                wx.navigateTo({ url: '/pages/login/login' });
              }
            }
          });
        } else {
          wx.showToast({ title: err.message || '购票失败', icon: 'none' });
        }
      });
    } else {
      api.buyTickets(scheduleId, selectedSeats).then(function(res) {
        wx.hideLoading();
        wx.showToast({ title: '购票成功', icon: 'success' });
        setTimeout(function() {
          wx.switchTab({ url: '/pages/tickets/tickets' });
        }, 1500);
      }).catch(function(err) {
        wx.hideLoading();
        if (err.code === 401) {
          wx.showModal({
            title: '提示',
            content: '登录已过期，请重新登录',
            success: function(res) {
              if (res.confirm) {
                wx.navigateTo({ url: '/pages/login/login' });
              }
            }
          });
        } else {
          wx.showToast({ title: err.message || '购票失败', icon: 'none' });
        }
      });
    }
  }
});
