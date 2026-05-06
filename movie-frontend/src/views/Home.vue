<template>
  <div class="home-container">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2>电影票务系统</h2>
          <div class="user-info">
            <el-avatar :size="36" :src="userAvatar" @click="showAvatarDialog = true" style="cursor: pointer">
              {{ username }}
            </el-avatar>
            <span>欢迎，{{ username }}</span>
            <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
          </div>
        </div>
      </el-header>
      <el-main>
        <div class="movie-section">
          <h3 class="section-title">🎬 热门电影</h3>
          <el-row :gutter="20" v-loading="moviesLoading">
            <el-col :span="6" v-for="movie in movies" :key="movie.id">
              <MovieCard :movie="movie" @refresh="loadMovies" />
            </el-col>
          </el-row>
          <el-empty v-if="!moviesLoading && movies.length === 0" description="暂无电影" />
        </div>

        <el-row :gutter="20" style="margin-top: 30px">
          <el-col :span="16">
            <el-card class="schedule-card">
              <template #header>
                <div class="card-header">
                  <span>📅 电影排期</span>
                </div>
              </template>
              <div class="filters">
                <el-select v-model="filters.cinemaId" placeholder="选择影院" clearable @change="handleFilterChange">
                  <el-option v-for="cinema in cinemas" :key="cinema.id" :label="cinema.name" :value="cinema.id">
                    <div class="cinema-option">
                      <img v-if="cinema.avatar" :src="cinema.avatar" class="cinema-avatar" />
                      <span>{{ cinema.name }}</span>
                    </div>
                  </el-option>
                </el-select>
                <el-select v-model="filters.movieId" placeholder="选择电影" clearable @change="handleFilterChange">
                  <el-option v-for="movie in movies" :key="movie.id" :label="movie.name" :value="movie.id" />
                </el-select>
              </div>
              <el-table :data="schedules" style="width: 100%; margin-top: 20px" v-loading="loading">
                <el-table-column prop="movieName" label="电影名称" width="150" />
                <el-table-column prop="cinemaName" label="影院名称" width="150">
                  <template #default="scope">
                    <div class="cinema-cell">
                      <img v-if="scope.row.cinemaAvatar" :src="scope.row.cinemaAvatar" class="cinema-avatar-sm" />
                      {{ scope.row.cinemaName }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="hall" label="放映厅" width="100" />
                <el-table-column label="放映时间" width="180">
                  <template #default="scope">{{ formatDateTime(scope.row.showTime) }}</template>
                </el-table-column>
                <el-table-column prop="price" label="票价" width="100">
                  <template #default="scope">
                    <el-tag type="success">¥{{ scope.row.price }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="totalSeats" label="座位数" width="100" />
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>📊 票房占比</span>
                </div>
              </template>
              <div ref="movieChart" class="chart"></div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>

    <el-dialog v-model="showAvatarDialog" title="更换头像" width="400px">
      <UserAvatar v-model="userAvatar" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getSchedules, getCinemaList, getMovieList, getUserInfo } from '../api'
import { formatDateTime } from '../utils'
import { useUserStore } from '../stores/user'
import MovieCard from '../components/MovieCard.vue'
import UserAvatar from '../components/UserAvatar.vue'

const router = useRouter()
const userStore = useUserStore()

const username = computed(() => userStore.username || '')
const userAvatar = ref('')
const showAvatarDialog = ref(false)
const loading = ref(false)
const moviesLoading = ref(false)
const schedules = ref([])
const cinemas = ref([])
const movies = ref([])
const movieChart = ref(null)

const filters = reactive({
  cinemaId: null,
  movieId: null
})

let movieInstance = null

onMounted(async () => {
  await Promise.all([loadUserInfo(), loadMovies(), loadCinemas(), loadSchedules()])
  await nextTick()
  initChart()
})

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.success) {
      userAvatar.value = res.avatar || ''
    }
  } catch (error) {
    console.error(error)
  }
}

const loadMovies = async () => {
  moviesLoading.value = true
  try {
    const res = await getMovieList()
    movies.value = res
  } catch (error) {
    console.error(error)
  } finally {
    moviesLoading.value = false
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
  loading.value = true
  try {
    const res = await getSchedules(filters)
    schedules.value = res
    await nextTick()
    updateChart()
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  loadSchedules()
}

const initChart = () => {
  if (movieChart.value) {
    movieInstance = echarts.init(movieChart.value)
    updateChart()
  }
}

const updateChart = () => {
  if (movieInstance && schedules.value.length > 0) {
    const movieData = {}
    schedules.value.forEach(s => {
      if (!movieData[s.movieName]) {
        movieData[s.movieName] = 0
      }
      movieData[s.movieName]++
    })
    
    const colors = ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4']
    
    movieInstance.setOption({
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: '70%',
          data: Object.keys(movieData).map((name, index) => ({
            value: movieData[name],
            name: name,
            itemStyle: { color: colors[index % colors.length] }
          })),
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          },
          label: { show: true, fontSize: 10 }
        }
      ]
    })
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: transparent;
}

.el-header {
  background: var(--gradient-primary);
  color: var(--color-foreground);
  line-height: 60px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
  border-bottom: 2px solid var(--color-border);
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
  font-size: 24px;
  color: var(--color-foreground);
  font-weight: 700;
  font-family: 'Righteous', sans-serif;
}

@keyframes headerSlideDown {
  from {
    opacity: 0;
    transform: translateY(-100%);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.el-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, var(--color-primary), var(--color-primary-dark), var(--color-primary));
  animation: headerShine 3s ease infinite;
}

@keyframes headerShine {
  0%, 100% {
    opacity: 0.5;
  }
  50% {
    opacity: 1;
  }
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
  font-size: 28px;
  font-weight: 800;
  background: linear-gradient(90deg, var(--color-primary), var(--color-primary-dark));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-size: 200% 200%;
  animation: textGradient 5s ease infinite;
  text-shadow: 0 2px 20px rgba(102, 126, 234, 0.3);
}

@keyframes textGradient {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info .el-avatar {
  border: 3px solid var(--color-primary);
  box-shadow: 0 0 15px rgba(102, 126, 234, 0.4);
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  position: relative;
}

.user-info .el-avatar::after {
  content: '';
  position: absolute;
  top: -3px;
  left: -3px;
  right: -3px;
  bottom: -3px;
  border-radius: 50%;
  border: 2px solid transparent;
  border-top-color: var(--color-primary);
  border-right-color: var(--color-primary-dark);
  animation: avatarRing 2s linear infinite;
}

@keyframes avatarRing {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.user-info .el-avatar:hover {
  transform: scale(1.15);
  box-shadow: 0 0 25px rgba(102, 126, 234, 0.6);
}

.user-info .el-avatar:hover::after {
  animation-duration: 1s;
}

.user-info span {
  font-size: 14px;
  color: rgba(26, 26, 46, 0.85);
  font-weight: 500;
  text-shadow: 0 1px 10px rgba(0, 0, 0, 0.3);
}

.el-main {
  padding: 30px;
  position: relative;
  z-index: 5;
}

.movie-section {
  margin-bottom: 40px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 24px;
  padding: 30px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  animation: fadeInUp 0.6s ease-out;
  position: relative;
  overflow: hidden;
}

.movie-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(102, 126, 234, 0.05), transparent);
  transition: left 0.6s ease;
}

.movie-section:hover::before {
  left: 100%;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.section-title {
  margin-bottom: 30px;
  color: var(--color-foreground);
  font-size: 28px;
  font-weight: 800;
  position: relative;
  padding-left: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.section-title::before {
  content: '🎬';
  font-size: 32px;
  animation: titleIconBounce 2s ease-in-out infinite;
  filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.5));
}

@keyframes titleIconBounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-12px);
  }
}

.section-title::after {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 8px;
  height: 36px;
  background: linear-gradient(180deg, var(--color-primary), var(--color-primary-dark));
  border-radius: 4px;
  box-shadow: 0 0 15px rgba(102, 126, 234, 0.6);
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

.cinema-avatar-sm {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 8px;
  vertical-align: middle;
  border: 2px solid rgba(102, 126, 234, 0.5);
}

.cinema-cell {
  display: flex;
  align-items: center;
}

.schedule-card, .chart-card {
  border-radius: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
  margin-bottom: 30px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
  transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  backdrop-filter: blur(20px);
  animation: cardScale 0.6s ease-out;
  position: relative;
}

@keyframes cardScale {
  from {
    opacity: 0;
    transform: scale(0.95) translateY(20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.schedule-card::before, .chart-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(196, 30, 58, 0.1), transparent);
  transition: left 0.8s ease;
  z-index: 1;
}

.schedule-card:hover::before, .chart-card:hover::before {
  left: 100%;
}

.schedule-card:hover, .chart-card:hover {
  transform: translateY(-12px) scale(1.02);
  box-shadow: 0 30px 70px rgba(102, 126, 234, 0.4);
  border-color: rgba(102, 126, 234, 0.4);
}

.card-header {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-foreground);
  background: linear-gradient(90deg, rgba(196, 30, 58, 0.2), rgba(118, 75, 162, 0.2));
  padding: 20px 30px;
  margin: 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  gap: 12px;
  position: relative;
  overflow: hidden;
}

.card-header::before {
  content: '';
  display: block;
  width: 6px;
  height: 24px;
  background: linear-gradient(180deg, var(--color-primary), var(--color-primary-dark));
  border-radius: 3px;
  box-shadow: 0 0 15px rgba(102, 126, 234, 0.5);
}

.card-header::after {
  content: '';
  position: absolute;
  right: 0;
  top: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(180deg, var(--color-primary), var(--color-primary-dark));
  opacity: 0;
  transition: opacity 0.3s ease;
}

.card-header:hover::after {
  opacity: 1;
}

.filters {
  display: flex;
  gap: 20px;
  margin-top: 25px;
  flex-wrap: wrap;
  padding: 5px 0;
}

.chart {
  width: 100%;
  height: 450px;
  position: relative;
}

:deep(.echarts) {
  border-radius: 16px;
  overflow: hidden;
}

:deep(.echarts-tooltip) {
  background: rgba(30, 30, 50, 0.95) !important;
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(20px);
}

:deep(.echarts-tooltip .echarts-tooltip-title) {
  color: var(--color-foreground) !important;
  font-weight: 700;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

:deep(.echarts-tooltip .echarts-tooltip-item) {
  color: rgba(255, 255, 255, 0.95) !important;
  font-weight: 600;
}

:deep(.echarts-series-pie-item) {
  transition: all 0.3s ease;
}

:deep(.echarts-series-pie-item:hover) {
  transform: scale(1.1);
  filter: brightness(1.2);
}

:deep(.echarts-legend-item) {
  color: rgba(255, 255, 255, 0.9);
  font-weight: 600;
  transition: all 0.3s ease;
}

:deep(.echarts-legend-item:hover) {
  color: var(--color-primary);
  transform: translateX(5px);
}

:deep(.echarts-legend-item.selected) {
  color: var(--color-primary);
}

:deep(.echarts-legend-item.is-inactive) {
  color: rgba(255, 255, 255, 0.3);
}

:deep(.echarts-legend-item.is-inactive:hover) {
  color: rgba(255, 255, 255, 0.5);
}

</style>
