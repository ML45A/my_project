// 开发环境用本地，部署时改为服务器地址
const API_BASE = 'http://localhost:8080/api';
// const API_BASE = 'http://47.110.48.22/api';

const DEFAULT_POSTER = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjMwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSIjZWVlIi8+PHRleHQgeD0iNTAlIiB5PSI1MCUiIGZpbGw9IiM5OTkiIGZvbnQtZmFtaWx5PSJBcmlhbCIgZm9udC1zaXplPSIyNCIgdGV4dC1hbmNob3I9Im1pZGRsZSI+Tm8gSW1hZ2U8L3RleHQ+PC9zdmc+';

const DEFAULT_AVATAR = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI1MCIgZmlsbD0iI2U1ZTVlNSIvPjx0ZXh0IHg9IjUwIiB5PSI1NSIgZmlsbD0iIzMzMyIgZm9udC1mYW1pbHk9IkFyaWFsIiBmb250LXNpemU9IjQwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiB0ZXh0PjwvL3N2Zz4=';

const request = (url, method = 'GET', data = {}) => {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token');
    wx.request({
      url: API_BASE + url,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
      },
      success: (res) => {
        if (res.statusCode === 401) {
          wx.removeStorageSync('token');
          reject({ message: '请先登录', code: 401 });
          return;
        }
        if (res.statusCode >= 400) {
          reject({ message: '请求失败', code: res.statusCode });
          return;
        }
        if (res.data.success !== false) {
          resolve(res.data);
        } else {
          const msg = res.data.message || '';
          if (msg.includes('token无效') || msg.includes('请先登录')) {
            wx.removeStorageSync('token');
            reject({ message: '请先登录', code: 401 });
          } else {
            reject(res.data);
          }
        }
      },
      fail: (err) => {
        reject(err);
      }
    });
  });
};

module.exports = {
  API_BASE,
  DEFAULT_POSTER,
  DEFAULT_AVATAR,
  
  // 认证
  login: (username, password) => 
    request('/auth/login', 'POST', { username, password }),
  register: (username, password, role = 'user', cinemaId = null) =>
    request('/auth/register', 'POST', { username, password, role, cinemaId }),
  
  // 电影
  getMovieList: () => request('/movies'),
  getExpectedMovies: () => request('/movies/expected'),
  getMovieById: (id) => request(`/movies/${id}`),
  
  // 影院
  getCinemaList: () => request('/cinema/list'),
  
  // 排片
  getSchedules: (movieId, cinemaId) => {
    let url = '/schedules?';
    if (movieId) url += `movieId=${movieId}&`;
    if (cinemaId) url += `cinemaId=${cinemaId}`;
    return request(url);
  },
  getScheduleById: (id) => request(`/schedules/${id}`),
  getSoldSeats: (scheduleId) => request(`/schedules/${scheduleId}/seats`),
  
  // 用户
  getUserInfo: () => request('/user/info'),
  updateNickname: (nickname) => request('/user/nickname', 'PUT', { nickname }),
  updateAvatar: (avatar) => request('/user/avatar', 'POST', { avatar }),
  buyTicket: (scheduleId, seatNumber) => 
    request('/user/ticket', 'POST', { scheduleId, seatNumber }),
  buyTickets: (scheduleId, seatNumbers) =>
    request('/user/tickets/batch', 'POST', { scheduleId, seatNumbers }),
  getMyTickets: () => request('/user/tickets'),
  refundTicket: (ticketId) => request('/user/ticket/' + ticketId, 'DELETE'),
  
  // 评论
  getMovieComments: function(movieId, page, size) {
    page = page || 1;
    size = size || 20;
    return request('/comments/movie/' + movieId + '?page=' + page + '&size=' + size);
  },
  getCinemaComments: function(cinemaId, page, size) {
    page = page || 1;
    size = size || 20;
    return request('/comments/cinema/' + cinemaId + '?page=' + page + '&size=' + size);
  },
  addComment: function(movieId, content, rating, cinemaId) {
    var data = { movieId: movieId, content: content, rating: rating };
    if (cinemaId) data.cinemaId = cinemaId;
    return request('/comments', 'POST', data);
  }
};
