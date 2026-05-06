<template>
  <div class="dashboard-container">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2>🎬 电影购票</h2>
          <div class="user-info">
            <el-avatar :size="36" :src="userAvatar" @click="showAvatarDialog = true" style="cursor: pointer">
              {{ nickname || username }}
            </el-avatar>
            <span>欢迎，{{ nickname || username }}</span>
            <el-button type="primary" size="small" @click="activeTab = 'movies'">电影</el-button>
            <el-button type="info" size="small" @click="activeTab = 'tickets'">我的票</el-button>
            <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
          </div>
        </div>
      </el-header>
      <el-main>
        <el-tabs v-model="activeTab" v-loading="loading">
          <el-tab-pane label="热门电影" name="movies">
            <el-row :gutter="20">
              <el-col :span="16">
                <el-card class="movie-section">
                  <template #header>
                    <div class="section-header">
                      <span class="section-title">🔥 热门电影</span>
                    </div>
                  </template>
                  <div class="movie-grid">
                    <div 
                      v-for="movie in movies" 
                      :key="movie.id" 
                      class="movie-item"
                      :class="{ active: selectedMovie?.id === movie.id }"
                      @click="selectMovie(movie)"
                    >
                      <img :src="movie.coverImage || '/default-movie.jpg'" class="movie-cover" />
                      <div class="movie-info">
                        <h4>{{ movie.name }}</h4>
                        <el-tag size="small" :type="movie.isPreSale ? 'warning' : 'info'">
                          {{ movie.isPreSale ? '预售' : '热映中' }}
                        </el-tag>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>

              <el-col :span="8">
                <el-card class="info-card">
                  <template #header>
                    <div class="card-header">{{ userStore.role === 'admin' ? '🏆 票房排行榜 TOP10' : '🔥 人气排行 TOP10' }}</div>
                  </template>
                  <div class="box-office-list">
                    <div v-for="(item, index) in boxOfficeTop10" :key="index" class="box-office-item" @click="goToMovie(item.movieId)">
                      <span class="rank" :class="{ top3: index < 3 }">{{ index + 1 }}</span>
                      <img :src="item.coverImage || '/default-movie.jpg'" class="rank-cover" />
                      <div class="rank-info">
                        <span class="name">{{ item.name }}</span>
                        <span class="revenue">{{ typeof item.revenue === 'number' ? '票房: ¥' + item.revenue : item.revenue }}</span>
                      </div>
                    </div>
                  </div>
                </el-card>

                <el-card class="info-card" style="margin-top: 20px">
                  <template #header>
                    <div class="card-header">⭐ 最受期待</div>
                  </template>
                  <div class="expected-list">
                    <div v-for="(item, index) in expectedTop5" :key="index" class="expected-item" @click="goToMovie(item.id)">
                      <img :src="item.coverImage || '/default-movie.jpg'" class="expected-cover" />
                      <div class="expected-info">
                        <span class="expected-name">{{ item.name }}</span>
                        <span class="expected-count">{{ item.wantWatch || 0 }}人想看</span>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </el-tab-pane>

          <el-tab-pane label="我的票" name="tickets">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>🎫 我的电影票</span>
                  <el-tag type="primary" size="small">{{ myTickets.length }} 张票</el-tag>
                </div>
              </template>
              <el-table :data="myTickets" v-loading="ticketsLoading" stripe style="width: 100%" @row-click="handleRowClick">
                <el-table-column prop="movieName" label="电影名称" min-width="140">
                  <template #default="scope">
                    <div class="movie-cell">
                      <img :src="getMovieCover(scope.row.movieName)" class="movie-cover-sm" />
                      <span class="movie-name-text">{{ scope.row.movieName }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="cinemaName" label="影院" min-width="120" />
                <el-table-column prop="hall" label="放映厅" width="100" />
                <el-table-column label="放映时间" min-width="170">
                  <template #default="scope">
                    <div class="time-cell">
                      <el-icon><Clock /></el-icon>
                      {{ formatDateTime(scope.row.showTime) }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="seatNumber" label="座位号" width="120">
                  <template #default="scope">
                    <span style="color: rgba(26, 26, 46, 0.85); font-weight: 600;">{{ scope.row.seatNumber }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="price" label="票价" width="100">
                  <template #default="scope">
                    <span style="color: rgba(102, 126, 234, 0.9); font-weight: 700;">¥{{ scope.row.price }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <div class="status-wrapper">
                      <div :class="['status-indicator', scope.row.status === 1 ? 'success' : 'inactive']"></div>
                      <span :class="['status-text', scope.row.status === 1 ? 'text-success' : 'text-inactive']">
                        {{ scope.row.status === 1 ? '已购' : '已退' }}
                      </span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="140" fixed="right" class-name="action-column">
                  <template #default="scope">
                    <div class="action-wrapper" v-if="scope.row.status === 1">
                      <el-button
                        type="danger"
                        size="small"
                        class="refund-btn"
                        @click.stop="handleRefund(scope.row.id)"
                      >
                        <el-icon><CloseBold /></el-icon>
                        <span>退票</span>
                      </el-button>
                    </div>
                    <div class="action-wrapper" v-else>
                      <el-button
                        type="primary"
                        size="small"
                        class="detail-btn"
                        @click.stop="viewTicketDetail(scope.row)"
                      >
                        <span>查看详情</span>
                        <el-icon><View /></el-icon>
                      </el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
              <el-empty
                v-if="!ticketsLoading && myTickets.length === 0"
                description="暂无购票记录"
                :image-size="100"
                class="empty-container"
              >
                <el-button type="primary" @click="activeTab = 'movies'">去购票</el-button>
              </el-empty>
            </el-card>
          </el-tab-pane>
        </el-tabs>
      </el-main>
    </el-container>

    <el-dialog v-model="showAvatarDialog" title="修改个人资料" width="400px">
      <el-form label-width="60px">
        <el-form-item label="昵称">
          <el-input v-model="nicknameForm.nickname" placeholder="请输入昵称" maxlength="20" />
        </el-form-item>
        <el-form-item label="头像">
          <UserAvatar v-model="userAvatar" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAvatarDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateNickname">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="buyDialogVisible" :title="selectedMovie ? selectedMovie.name + ' - 购票' : '购票'" width="900px">
      <div v-if="selectedMovie">
        <el-alert v-if="selectedMovie.isPreSale" type="warning" :closable="false" style="margin-bottom: 20px;">
          该电影为预售电影，暂不可购买，敬请期待！
        </el-alert>
        
        <div v-if="!selectedMovie.isPreSale">
          <el-form :inline="true" :model="scheduleForm">
            <el-form-item label="电影院">
              <el-select v-model="scheduleForm.cinemaId" placeholder="选择电影院" style="width: 200px">
                <el-option v-for="c in cinemas" :key="c.id" :label="c.name" :value="c.id">
                  <div class="cinema-option">
                    <img v-if="c.avatar" :src="c.avatar" class="cinema-avatar" />
                    <span>{{ c.name }}</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
          </el-form>

          <el-table :data="filteredSchedules" style="width: 100%">
            <el-table-column label="电影" width="90" class-name="movie-col">
              <template #default="scope">
                <img :src="selectedMovie.coverImage" class="table-movie-cover" />
              </template>
            </el-table-column>
            <el-table-column prop="cinemaName" label="影院" width="160" class-name="cinema-col" />
            <el-table-column prop="hall" label="放映厅" width="100" class-name="hall-col" />
            <el-table-column label="放映时间" width="200" class-name="time-col">
              <template #default="scope">
                <div class="table-time-cell">
                  <el-icon><Clock /></el-icon>
                  <span>{{ formatDateTime(scope.row.showTime) }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="price" label="票价" width="90" class-name="price-col">
              <template #default="scope">
                <span class="table-price-text">¥{{ scope.row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" class-name="action-col">
              <template #default="scope">
                <el-button
                  type="primary"
                  size="small"
                  class="buy-btn"
                  @click="handleSelectSchedule(scope.row)"
                >
                  <span>选座购票</span>
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-empty v-if="scheduleForm.cinemaId && filteredSchedules.length === 0" description="暂无场次" />
        </div>
      </div>
    </el-dialog>

    <SeatSelector v-model="seatVisible" :schedule="selectedSchedule" @success="handleBuySuccess" />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getSchedules,
  getCinemaList,
  getMovieList,
  getMyTickets,
  getUserInfo,
  refundTicket,
  getAdminBoxOffice,
  getExpectedMovies,
  updateNickname,
} from '../api'
import { formatDateTime } from '../utils'
import { useUserStore } from '../stores/user'
import SeatSelector from '../components/SeatSelector.vue'
import UserAvatar from '../components/UserAvatar.vue'
import { Clock, Location, Money, Check, CloseBold, View, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const username = computed(() => userStore.username || '')
const userAvatar = ref('')
const nickname = ref('')
const showAvatarDialog = ref(false)
const nicknameForm = reactive({
  nickname: ''
})
const activeTab = ref('movies')
const loading = ref(false)
const ticketsLoading = ref(false)

const movies = ref([])
const cinemas = ref([])
const schedules = ref([])
const myTickets = ref([])
const boxOfficeTop10 = ref([])
const expectedTop5 = ref([])

const selectedMovie = ref(null)
const selectedSchedule = ref(null)
const seatVisible = ref(false)
const buyDialogVisible = ref(false)

const scheduleForm = reactive({
  cinemaId: null
})

const filteredSchedules = computed(() => {
  if (!selectedMovie.value || !scheduleForm.cinemaId) return []
  
  const movieId = Number(selectedMovie.value.id)
  const cinemaId = Number(scheduleForm.cinemaId)
  
  return schedules.value.filter(s => {
    return Number(s.movieId) === movieId && Number(s.cinemaId) === cinemaId
  })
})

onMounted(async () => {
  await Promise.all([loadUserInfo(), loadMovies(), loadCinemas(), loadSchedules(), loadMyTickets()])
  await loadBoxOffice()
})

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.success) {
      userAvatar.value = res.avatar || ''
      nickname.value = res.nickname || ''
      nicknameForm.nickname = res.nickname || ''
    }
  } catch (error) {
    console.error(error)
  }
}

const handleUpdateNickname = async () => {
  if (!nicknameForm.nickname.trim()) {
    ElMessage.warning('请输入昵称')
    return
  }
  try {
    const res = await updateNickname(nicknameForm.nickname)
    if (res && res.success) {
      nickname.value = nicknameForm.nickname
      showAvatarDialog.value = false
      nicknameForm.nickname = ''
      ElMessage.success('修改成功')
    }
  } catch (error) {
    console.error(error)
  }
}

const loadMovies = async () => {
  loading.value = true
  try {
    const res = await getMovieList()
    movies.value = res.map((m) => ({
      ...m,
      isPreSale: m.status === 0
    }))
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadCinemas = async () => {
  try {
    const res = await getCinemaList()
    cinemas.value = res
  } catch (error) {
    console.error(error)
  }
}

const loadSchedules = async () => {
  try {
    const res = await getSchedules()
    schedules.value = res
  } catch (error) {
    console.error(error)
  }
}

const loadMyTickets = async () => {
  ticketsLoading.value = true
  try {
    const res = await getMyTickets()
    myTickets.value = res
  } catch (error) {
    console.error(error)
  } finally {
    ticketsLoading.value = false
  }
}

const loadBoxOffice = async () => {
  const role = userStore.role || ''
  if (role === 'admin') {
    try {
      const res = await getAdminBoxOffice()
      const movieRevenue = res.movieRevenue || {}
      const sorted = Object.entries(movieRevenue)
        .map(([name, revenue]) => ({ name, revenue }))
        .sort((a, b) => b.revenue - a.revenue)
        .slice(0, 10)

      boxOfficeTop10.value = sorted.map(item => {
        const movie = movies.value.find(m => m.name === item.name)
        return { ...item, movieId: movie?.id, coverImage: movie?.coverImage }
      })
    } catch (e) {
      console.error(e)
    }
  } else {
    // 普通用户：按想看人数排序，显示人气排行
    const sorted = [...movies.value]
      .filter(m => m.status !== 0)
      .sort((a, b) => (b.wantWatch || 0) - (a.wantWatch || 0))
      .slice(0, 10)
    boxOfficeTop10.value = sorted.map(m => ({
      name: m.name,
      revenue: (m.wantWatch || 0) + '人想看',
      movieId: m.id,
      coverImage: m.coverImage
    }))
  }

  try {
    const expectedRes = await getExpectedMovies()
    expectedTop5.value = expectedRes || []
  } catch (e) {
    console.error(e)
  }
}

const selectMovie = (movie) => {
  router.push('/movie/' + movie.id)
}

const goToMovie = (movieId) => {
  const movie = movies.value.find(m => m.id === movieId)
  if (movie) {
    selectMovie(movie)
  }
}

const handleSelectSchedule = (schedule) => {
  selectedSchedule.value = schedule
  buyDialogVisible.value = false
  seatVisible.value = true
}

const handleBuySuccess = () => {
  seatVisible.value = false
  loadMyTickets()
  activeTab.value = 'tickets'
}

const handleRefund = async (ticketId) => {
  try {
    const res = await refundTicket(ticketId)
    if (res.success) {
      ElMessage.success('退票成功')
      await loadMyTickets()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    console.error(error)
  }
}

const handleRowClick = (row) => {
  viewTicketDetail(row)
}

const viewTicketDetail = (ticket) => {
  ElMessage.info(`查看票务详情：${ticket.movieName}`)
}

const getMovieCover = (movieName) => {
  const movie = movies.value.find(m => m.name === movieName)
  return movie?.coverImage || '/default-movie.jpg'
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.dashboard-container {
  min-height: 100vh;
  background: var(--color-surface);
}

.el-header {
  background: var(--color-surface-dark);
  color: var(--color-foreground);
  line-height: 60px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 30px;
}

.header-content h2 {
  margin: 0;
  font-size: 22px;
  color: var(--color-foreground);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info .el-avatar {
  border: 2px solid var(--color-primary);
}

.user-info span {
  font-size: 14px;
  color: var(--color-foreground);
  font-weight: 600;
}

.el-main {
  padding: 20px;
}
.movie-section, .info-card {
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  margin-bottom: 20px;
  background: var(--color-surface);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-foreground);
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
}

.movie-item {
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
  transition: transform 0.2s;
}

.movie-item:hover {
  transform: translateY(-5px);
}

.movie-info {
  padding: 12px;
  background: var(--color-muted);
  text-align: center;
}

.movie-info h4 {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: var(--color-foreground);
}

.box-office-list {
  max-height: 400px;
  overflow-y: auto;
}

.box-office-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.02);
}

.box-office-item:hover {
  background: rgba(196, 30, 58, 0.1);
}

.box-office-item .rank {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: var(--color-muted);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  margin-right: 10px;
  color: var(--color-foreground);
}

.box-office-item .rank.top3 {
  background: linear-gradient(135deg, #f59e0b, #ef4444);
}

.rank-cover {
  width: 45px;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
  margin-right: 10px;
}

.rank-info {
  flex: 1;
}

.rank-info .name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-foreground);
}

.rank-info .revenue {
  font-size: 12px;
  color: var(--color-primary);
}

.expected-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.expected-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.02);
}

.expected-item:hover {
  background: rgba(196, 30, 58, 0.1);
}

.expected-cover {
  width: 50px;
  height: 70px;
  object-fit: cover;
  border-radius: 6px;
  margin-right: 12px;
}

.expected-info {
  flex: 1;
}

.expected-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-foreground);
}

.expected-count {
  font-size: 12px;
  color: var(--color-primary);
}

.movie-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.movie-cover-sm {
  width: 50px;
  height: 70px;
  object-fit: cover;
  border-radius: 4px;
}

.movie-name-text {
  color: var(--color-foreground);
  font-weight: 500;
}
.section-title {
  font-size: 22px;
  font-weight: 800;
  color: rgba(26, 26, 46, 0.95);
  display: flex;
  align-items: center;
  gap: 10px;
}

.section-title::before {
  content: '🔥';
  font-size: 24px;
  animation: titleIconPulse 2s ease-in-out infinite;
}

@keyframes titleIconPulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.2);
  }
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 25px;
}

.movie-item {
  cursor: pointer;
  border-radius: 20px;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  border: 3px solid transparent;
  background: rgba(255, 255, 255, 0.05);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  animation: cardAppear 0.6s ease-out;
  animation-delay: calc(var(--index) * 0.1s);
  position: relative;
  overflow: hidden;
}

@keyframes cardAppear {
  from {
    opacity: 0;
    transform: translateY(30px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.movie-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(180deg, rgba(102, 126, 234, 0.3), transparent);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.movie-item:hover::before {
  opacity: 1;
}

.movie-item:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 50px rgba(102, 126, 234, 0.4);
  border-color: var(--color-primary);
}

.movie-item.active {
  border-color: var(--color-primary);
  box-shadow: 0 0 30px rgba(102, 126, 234, 0.5);
}

.movie-cover {
  width: 100%;
  height: 320px;
  object-fit: cover;
  border-radius: 8px;
  transition: opacity 0.3s ease;
}

.movie-item:hover .movie-cover {
  opacity: 0.9;
}

.movie-info {
  padding: 15px;
  text-align: center;
  background: rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
}

.movie-info h4 {
  margin: 0 0 10px 0;
  font-size: 15px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: var(--color-foreground);
  font-weight: 700;
}

.movie-meta {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.cinema-option {
  display: flex;
  align-items: center;
  gap: 10px;
}

.cinema-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid rgba(102, 126, 234, 0.5);
}

.table-movie-cover {
  width: 65px;
  height: 90px;
  object-fit: cover;
  border-radius: 6px;
}

.box-office-list {
  max-height: 520px;
  overflow-y: auto;
}

.box-office-list::-webkit-scrollbar {
  width: 8px;
}

.box-office-list::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 4px;
}

.box-office-list::-webkit-scrollbar-thumb {
  background: linear-gradient(180deg, var(--color-primary), var(--color-primary-dark));
  border-radius: 4px;
}

.expected-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.expected-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.05), rgba(255, 255, 255, 0.02));
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.expected-item:hover {
  transform: translateX(10px);
  box-shadow: 0 8px 30px rgba(196, 30, 58, 0.2);
  border-color: rgba(102, 126, 234, 0.4);
  background: linear-gradient(90deg, rgba(196, 30, 58, 0.1), rgba(118, 75, 162, 0.1));
}

.expected-cover {
  width: 60px;
  height: 80px;
  object-fit: cover;
  border-radius: 12px;
  margin-right: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
  transition: transform 0.3s ease;
}

.expected-item:hover .expected-cover {
  transform: scale(1.05) rotate(3deg);
}

.expected-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.expected-name {
  font-size: 16px;
  font-weight: 700;
  color: rgba(26, 26, 46, 0.95);
  margin-bottom: 5px;
}

.expected-count {
  font-size: 13px;
  color: rgba(102, 126, 234, 0.9);
  font-weight: 600;
}

.box-office-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 16px;
  margin-bottom: 10px;
  background: rgba(255, 255, 255, 0.02);
}

.box-office-item:hover {
  background: linear-gradient(90deg, rgba(196, 30, 58, 0.15), rgba(118, 75, 162, 0.1));
  transform: translateX(10px);
  border-left: 3px solid var(--color-primary);
}

.box-office-item .rank {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(196, 30, 58, 0.15), rgba(118, 75, 162, 0.15));
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 800;
  margin-right: 15px;
  color: rgba(26, 26, 46, 0.9);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.box-office-item .rank.top3 {
  background: linear-gradient(135deg, #ffd700, #ff6b6b);
  color: var(--color-foreground);
  box-shadow: 0 0 20px rgba(255, 215, 0, 0.5);
  animation: rankGlow 2s ease-in-out infinite;
}

@keyframes rankGlow {
  0%, 100% {
    box-shadow: 0 0 20px rgba(255, 215, 0, 0.5);
  }
  50% {
    box-shadow: 0 0 30px rgba(255, 215, 0, 0.8);
  }
}

.rank-cover {
  width: 55px;
  height: 70px;
  object-fit: cover;
  border-radius: 12px;
  margin-right: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
  transition: transform 0.3s ease;
}

.box-office-item:hover .rank-cover {
  transform: scale(1.05);
}

.rank-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.rank-info .name {
  font-size: 15px;
  font-weight: 700;
  color: rgba(26, 26, 46, 0.95);
  margin-bottom: 5px;
}

.rank-info .revenue {
  font-size: 14px;
  color: rgba(102, 126, 234, 0.95);
  font-weight: 800;
}

.movie-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.movie-name-text {
  color: #ffffff;
  font-weight: 700;
  font-size: 15px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 150px;
  transition: all 0.3s ease;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

.table-time-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: rgba(26, 26, 46, 0.85);
  font-weight: 600;
  font-size: 14px;
}

.table-time-cell .el-icon {
  font-size: 16px;
  color: var(--color-primary);
}

.table-price-text {
  color: rgba(102, 126, 234, 0.95);
  font-weight: 700;
  font-size: 15px;
}

:deep(.buy-btn) {
  border-radius: 10px;
  font-weight: 700;
  font-size: 13px;
  padding: 6px 18px;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  position: relative;
  overflow: hidden;
}

:deep(.buy-btn::before) {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

:deep(.buy-btn:hover::before) {
  left: 100%;
}

:deep(.buy-btn:hover) {
  opacity: 0.9;
}

:deep(.buy-btn .el-icon) {
  font-size: 14px;
  transition: transform 0.3s ease;
}

:deep(.buy-btn:hover .el-icon) {
  transform: translateX(4px) scale(1.1);
}

:deep(.buy-btn span) {
  margin-right: 4px;
}

:deep(.buy-btn span) {
  color: rgba(255, 255, 255, 0.95);
}

:deep(.buy-btn:hover span) {
  color: rgba(255, 255, 255, 0.95);
}

:deep(.movie-col .el-table__cell) {
  background: rgba(102, 126, 234, 0.03);
}

:deep(.cinema-col .el-table__cell) {
  background: rgba(118, 75, 162, 0.03);
}

:deep(.hall-col .el-table__cell) {
  background: rgba(102, 126, 234, 0.03);
}

:deep(.time-col .el-table__cell) {
  background: rgba(118, 75, 162, 0.03);
}

:deep(.price-col .el-table__cell) {
  background: rgba(102, 126, 234, 0.03);
}

:deep(.action-col .el-table__cell) {
  background: rgba(118, 75, 162, 0.03);
}

.card-header {
  font-size: 20px;
  font-weight: 800;
  color: rgba(26, 26, 46, 0.95);
  background: linear-gradient(90deg, rgba(196, 30, 58, 0.15), rgba(118, 75, 162, 0.15));
  padding: 18px 25px;
  margin: 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-header::before {
  content: '';
  display: block;
  width: 6px;
  height: 26px;
  background: linear-gradient(180deg, var(--color-primary), var(--color-primary-dark));
  border-radius: 3px;
  box-shadow: 0 0 15px rgba(102, 126, 234, 0.5);
}
:deep(.el-table__body tr:nth-child(even) td) {
  background: rgba(40, 40, 80, 0.7) !important;
}
:deep(.el-table__body tr:nth-child(even) td) {
  background: rgba(40, 40, 80, 0.7) !important;
}
:deep(.el-table--border::after),
:deep(.el-table--border::before),
:deep(.el-table--group::after),
.seat-text {
  color: rgba(26, 26, 46, 0.9);
  font-weight: 600;
  font-size: 14px;
}

.price-text {
  color: rgba(102, 126, 234, 0.95);
  font-weight: 700;
  font-size: 14px;
}

.status-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.status-wrapper:hover {
  background: rgba(255, 255, 255, 0.05);
}

.status-indicator {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  transition: all 0.3s ease;
}

.status-indicator.success {
  background: linear-gradient(135deg, var(--color-success), #38ef7d);
  box-shadow: 0 0 10px rgba(17, 153, 142, 0.5);
  animation: statusPulse 2s ease-in-out infinite;
}

.status-indicator.inactive {
  background: linear-gradient(135deg, rgba(108, 117, 125, 0.5), rgba(147, 151, 159, 0.5));
  box-shadow: none;
}

@keyframes statusPulse {
  0%, 100% {
    box-shadow: 0 0 10px rgba(17, 153, 142, 0.5);
  }
  50% {
    box-shadow: 0 0 20px rgba(17, 153, 142, 0.8);
  }
}

.status-text {
  font-weight: 600;
  font-size: 14px;
  transition: all 0.3s ease;
}

.status-text.text-success {
  color: rgba(17, 153, 142, 0.95);
  font-weight: 700;
}

.status-text.text-inactive {
  color: rgba(108, 117, 125, 0.9);
  font-weight: 600;
}

.action-wrapper {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.action-column {
  position: relative;
}

.action-column::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: linear-gradient(180deg, var(--color-primary), var(--color-primary-dark), var(--color-primary));
  box-shadow: 0 0 10px rgba(102, 126, 234, 0.5);
}
:deep(.action-wrapper .el-button) {
  border-radius: 10px;
  font-weight: 700;
  font-size: 13px;
  padding: 6px 16px;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  position: relative;
  overflow: hidden;
}

:deep(.action-wrapper .el-button::before) {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

:deep(.action-wrapper .el-button:hover::before) {
  left: 100%;
}

:deep(.action-wrapper .el-button:hover) {
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.4);
}

:deep(.action-wrapper .el-button:active) {
  opacity: 0.85;
}

:deep(.action-wrapper .el-button--danger) {
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: var(--color-foreground);
  box-shadow: 0 6px 20px rgba(231, 76, 60, 0.4);
  border: none;
}

:deep(.action-wrapper .el-button--danger:hover) {
  background: linear-gradient(135deg, #c0392b 0%, #e74c3c 100%);
  box-shadow: 0 10px 30px rgba(231, 76, 60, 0.5);
}

:deep(.action-wrapper .el-button--primary) {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: var(--color-foreground);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
  border: none;
}

:deep(.action-wrapper .el-button--primary:hover) {
  background: linear-gradient(135deg, var(--color-primary-dark) 0%, var(--color-primary) 100%);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.5);
}

:deep(.action-wrapper .el-button .el-icon) {
  font-size: 14px;
  margin-right: 4px;
  transition: transform 0.3s ease;
}

:deep(.action-wrapper .el-button:hover .el-icon) {
  transform: scale(1.2) rotate(10deg);
}

:deep(.action-wrapper .el-button span) {
  margin-right: 6px;
}

:deep(.action-wrapper .el-button .el-icon) {
  margin-left: 4px;
}

.empty-container {
  padding: 40px 20px;
}
</style>
