import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  withCredentials: true
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    if (error.response) {
      if (error.response.status === 401) {
        ElMessage.error('请先登录')
        localStorage.removeItem('token')
        localStorage.removeItem('role')
        router.push('/login')
      } else {
        ElMessage.error(error.response.data?.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误')
    }
    return Promise.reject(error)
  }
)

export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const getSchedules = (params) => request.get('/schedules', { params })
export const addSchedule = (data) => request.post('/schedules', data)
export const deleteSchedule = (id) => request.delete(`/schedules/${id}`)
export const getSoldSeats = (scheduleId) => request.get(`/schedules/${scheduleId}/seats`)
export const getCinemaList = () => request.get('/cinema/list')
export const getMovieList = () => request.get('/movies')
export const getMovieById = (id) => request.get(`/movies/${id}`)
export const updateMovie = (id, data) => request.put(`/movies/${id}`, data)
export const getExpectedMovies = () => request.get('/movies/expected')
export const getMovieComments = (movieId, page, size) => request.get(`/comments/movie/${movieId}`, { params: { page, size } })
export const addComment = (data) => request.post('/comments', data)

export const getAdminBoxOffice = () => request.get('/admin/boxoffice')
export const getAdminCinemas = () => request.get('/admin/cinemas')
export const getAdminTickets = () => request.get('/admin/tickets')

export const getCinemaBoxOffice = () => request.get('/cinema/boxoffice')
export const getCinemaTickets = () => request.get('/cinema/tickets')
export const getCinemaHalls = () => request.get('/cinema/halls')
export const getRevenueTrend = () => request.get('/cinema/trend')
export const addCinemaHall = (data) => request.post('/cinema/halls', data)
export const deleteCinemaHall = (id) => request.delete(`/cinema/halls/${id}`)

export const buyTicket = (data) => request.post('/user/ticket', data)
export const buyTicketsBatch = (data) => request.post('/user/tickets/batch', data)
export const refundTicket = (ticketId) => request.delete(`/user/ticket/${ticketId}`)
export const getMyTickets = () => request.get('/user/tickets')
export const getUserInfo = () => request.get('/user/info')
export const updateUserAvatar = (data) => request.post('/user/avatar', data, {
  headers: { 'Content-Type': 'multipart/form-data' }
})
export const updateNickname = (nickname) => request.put('/user/nickname', { nickname })

export const uploadMovieCover = (data) => request.post('/file/upload/movie/cover', data, {
  headers: { 'Content-Type': 'multipart/form-data' }
})
export const uploadCinemaAvatar = (data) => request.post('/file/upload/cinema/avatar', data, {
  headers: { 'Content-Type': 'multipart/form-data' }
})
export const uploadUserAvatar = (data) => request.post('/file/upload/user/avatar', data, {
  headers: { 'Content-Type': 'multipart/form-data' }
})

export const deleteMovie = (id) => request.delete(`/movies/${id}`)
export const deleteCinema = (id) => request.delete(`/cinemas/${id}`)
