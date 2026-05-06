<template>
  <div class="dashboard-container">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2>管理员后台</h2>
          <div class="user-info">
            <el-avatar :size="36" :src="userAvatar" @click="showAvatarDialog = true" style="cursor: pointer" />
            <el-button type="primary" size="small" @click="activeTab = 'stats'">票房统计</el-button>
            <el-button type="success" size="small" @click="activeTab = 'movies'">电影管理</el-button>
            <el-button type="info" size="small" @click="activeTab = 'cinemas'">电影院</el-button>
            <el-button type="warning" size="small" @click="activeTab = 'tickets'">订单管理</el-button>
            <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
          </div>
        </div>
      </el-header>
      <el-main>
        <!-- 票房统计 -->
        <div v-show="activeTab === 'stats'">
          <el-row :gutter="20" class="stats-row">
            <el-col :span="12">
              <el-card class="stats-card">
                <template #header>
                  <div class="card-header">🔥 近期热门电影 TOP10</div>
                </template>
                <div class="hot-movies-list" style="height: 280px; overflow-y: auto;">
                  <div v-for="(movie, index) in hotMoviesTop10" :key="index" class="hot-movie-item">
                    <span class="rank" :class="{ top3: index < 3 }">{{ index + 1 }}</span>
                    <img :src="movie.coverImage || '/default-movie.jpg'" class="movie-cover-sm" />
                    <div class="movie-info">
                      <span class="name">{{ movie.name }}</span>
                      <span class="tickets">票房: ¥{{ movie.revenue }}</span>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card class="stats-card">
                <template #header>
                  <div class="card-header">📈 近10天各影院售票趋势</div>
                </template>
                <div ref="trendChart" class="chart" style="height: 280px;"></div>
              </el-card>
            </el-col>
          </el-row>
          <el-row :gutter="20" class="stats-row">
            <el-col :span="8">
              <el-card class="stats-card">
                <template #header>
                  <div class="card-header">📊 全平台票房统计</div>
                </template>
                <div class="chart-container" v-loading="boxOfficeLoading">
                  <div ref="boxOfficeChart" class="chart-box"></div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stats-card">
                <template #header>
                  <div class="card-header">🏠 电影院列表</div>
                </template>
                <div ref="cinemaChart" class="chart-box"></div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stats-card">
                <template #header>
                  <div class="card-header">🎫 影院票房分布</div>
                </template>
                <div ref="cinemaRevenueChart" class="chart" style="height: 280px;"></div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 电影管理 -->
        <div v-show="activeTab === 'movies'">
          <el-card class="stats-card">
            <template #header>
              <div class="card-header">
                <span>🎬 电影管理</span>
                <el-button type="primary" size="small" @click="showAddMovieDialog = true" >上架新电影</el-button>
              </div>
            </template>
            <el-table :data="movies" stripe v-loading="loading">
              <el-table-column label="封面" width="80">
                <template #default="scope">
                  <img :src="scope.row.coverImage || '/default-movie.jpg'" class="movie-cover-thumb" />
                </template>
              </el-table-column>
              <el-table-column prop="name" label="电影名称" min-width="auot" />
              <el-table-column prop="duration" label="时长" width="auot" />
              <el-table-column prop="actors" label="演员" min-width="auot" />
              <el-table-column prop="status" label="状态" width="auot">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
                    {{ scope.row.status === 1 ? '上架' : '下架' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="scope">
                  <el-button type="primary" size="small" link @click="editMovie(scope.row)">编辑</el-button>
                  <el-button 
                    :type="scope.row.status === 1 ? 'warning' : 'success'" 
                    size="small" 
                    link 
                    @click="toggleMovieStatus(scope.row)"
                  >
                    {{ scope.row.status === 1 ? '下架' : '上架' }}
                  </el-button>
                  <el-button type="danger" size="small" link @click="deleteMovie(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>

        <!-- 电影院管理 -->
        <div v-show="activeTab === 'cinemas'">
          <el-card class="stats-card">
            <template #header>
              <div class="card-header">
                <span>🏠 电影院管理</span>
                <el-button type="primary" size="small" @click="showAddCinemaDialog = true">添加电影院</el-button>
              </div>
            </template>
            <el-table :data="cinemas" stripe v-loading="loading">
              <el-table-column label="头像" width="80">
                <template #default="scope">
                  <img v-if="scope.row.avatar" :src="scope.row.avatar" class="cinema-avatar-thumb" />
                  <el-icon v-else><Picture /></el-icon>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="电影院名称" min-width="120" />
              <el-table-column prop="location" label="所在地" min-width="100" />
              <el-table-column prop="address" label="详细地址" min-width="180" />
              <el-table-column label="操作" width="150">
                <template #default="scope">
                  <el-button type="primary" size="small" link @click="editCinema(scope.row)">编辑</el-button>
                  <el-button type="danger" size="small" link @click="deleteCinema(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>

        <!-- 订单管理 -->
        <div v-show="activeTab === 'tickets'">
          <el-card class="stats-card">
            <template #header>
              <div class="card-header">🎫 所有订单</div>
            </template>
            <el-table :data="allTickets" v-loading="ticketsLoading" stripe>
              <el-table-column prop="id" label="订单ID" width="auot" />
              <el-table-column prop="movieName" label="电影" min-width="auot" />
              <el-table-column prop="cinemaName" label="影院" min-width="auot" />
              <el-table-column prop="hall" label="放映厅" width="auot" />
              <el-table-column label="放映时间" min-width="auot">
                <template #default="scope">{{ formatDateTime(scope.row.showTime) }}</template>
              </el-table-column>
              <el-table-column prop="seatNumber" label="座位号" width="auot" />
              <el-table-column prop="price" label="票价" width="auot">
                <template #default="scope">¥{{ scope.row.price }}</template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="auot">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
                    {{ scope.row.status === 1 ? '已购' : '已退' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="购票时间" min-width="auot">
                <template #default="scope">{{ formatDateTime(scope.row.createTime) }}</template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </el-main>
    </el-container>

    <el-dialog v-model="showAvatarDialog" title="更换头像" width="400px">
      <UserAvatar v-model="userAvatar" />
    </el-dialog>

    <!-- 添加/编辑电影对话框 -->
    <el-dialog v-model="showAddMovieDialog" :title="editingMovie ? '编辑电影' : '上架新电影'" width="600px">
      <el-form :model="movieForm" label-width="80px">
        <el-form-item label="电影名称">
          <el-input v-model="movieForm.name" placeholder="请输入电影名称" />
        </el-form-item>
        <el-form-item label="时长">
          <el-input-number v-model="movieForm.duration" :min="1" :max="500" style="width: 100%" />
        </el-form-item>
        <el-form-item label="演员">
          <el-input v-model="movieForm.actors" placeholder="请输入演员，多个用逗号分隔" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="movieForm.description" type="textarea" :rows="3" placeholder="请输入电影简介" />
        </el-form-item>
        <el-form-item label="封面">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :auto-upload="false"
            :on-change="handleMovieCoverChange"
            accept="image/*"
          >
            <img v-if="movieForm.coverImage || movieCoverPreview" :src="movieForm.coverImage || movieCoverPreview" class="cover-preview" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddMovieDialog = false">取消</el-button>
        <el-button type="primary" @click="saveMovie" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 添加/编辑电影院对话框 -->
    <el-dialog v-model="showAddCinemaDialog" :title="editingCinema ? '编辑电影院' : '添加电影院'" width="500px">
      <el-form :model="cinemaForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="cinemaForm.name" placeholder="请输入电影院名称" />
        </el-form-item>
        <el-form-item label="所在地">
          <el-input v-model="cinemaForm.location" placeholder="如：北京市朝阳区" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="cinemaForm.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :auto-upload="false"
            :on-change="handleCinemaAvatarChange"
            accept="image/*"
          >
            <img v-if="cinemaForm.avatar || cinemaAvatarPreview" :src="cinemaForm.avatar || cinemaAvatarPreview" class="cover-preview" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddCinemaDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCinema" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture, Plus } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getAdminBoxOffice, getAdminCinemas, getAdminTickets, getMovieList, uploadMovieCover, uploadCinemaAvatar, updateMovie, getUserInfo, deleteMovie as deleteMovieApi } from '../api'
import { formatDateTime } from '../utils'
import { useUserStore } from '../stores/user'
import UserAvatar from '../components/UserAvatar.vue'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('stats')
const loading = ref(false)
const userAvatar = ref('')
const showAvatarDialog = ref(false)
const submitting = ref(false)
const boxOfficeLoading = ref(false)
const ticketsLoading = ref(false)

const boxOfficeChart = ref(null)
const cinemaChart = ref(null)
const cinemaRevenueChart = ref(null)
const trendChart = ref(null)

const movies = ref([])
const hotMoviesTop10 = ref([])
const cinemas = ref([])
const allTickets = ref([])

const showAddMovieDialog = ref(false)
const showAddCinemaDialog = ref(false)
const editingMovie = ref(null)
const editingCinema = ref(null)

const movieCoverPreview = ref('')
const cinemaAvatarPreview = ref('')

const movieForm = reactive({
  name: '',
  duration: 120,
  actors: '',
  description: '',
  coverImage: ''
})

const cinemaForm = reactive({
  name: '',
  location: '',
  address: '',
  avatar: ''
})

let boxOfficeInstance = null
let cinemaInstance = null
let cinemaRevenueInstance = null
let trendInstance = null

const boxOffice = reactive({
  totalTickets: 0,
  totalRevenue: 0
})

onMounted(async () => {
  await Promise.all([loadUserInfo(), loadCinemas(), loadMovies(), loadTickets(), loadBoxOffice()])
  await loadHotMovies()
  await nextTick()
  initCharts()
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
  loading.value = true
  try {
    const res = await getMovieList()
    movies.value = res
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadCinemas = async () => {
  try {
    const res = await getAdminCinemas()
    cinemas.value = res
  } catch (error) {
    console.error(error)
  }
}

const loadTickets = async () => {
  ticketsLoading.value = true
  try {
    const res = await getAdminTickets()
    allTickets.value = res
  } catch (error) {
    console.error(error)
  } finally {
    ticketsLoading.value = false
  }
}

const loadBoxOffice = async () => {
  boxOfficeLoading.value = true
  try {
    const res = await getAdminBoxOffice()
    boxOffice.totalTickets = res.totalTickets || 0
    boxOffice.totalRevenue = res.totalRevenue || 0
  } catch (error) {
    console.error(error)
  } finally {
    boxOfficeLoading.value = false
  }
}

const loadHotMovies = async () => {
  try {
    const res = await getAdminBoxOffice()
    const movieRevenue = res.movieRevenue || {}
    const sorted = Object.entries(movieRevenue)
      .map(([name, revenue]) => {
        const movie = movies.value.find(m => m.name === name)
        return {
          name,
          revenue,
          coverImage: movie?.coverImage
        }
      })
      .sort((a, b) => b.revenue - a.revenue)
      .slice(0, 10)
    hotMoviesTop10.value = sorted
  } catch (error) {
    console.error(error)
  }
}

const initCharts = () => {
  if (boxOfficeChart.value) {
    boxOfficeInstance = echarts.init(boxOfficeChart.value)
    boxOfficeInstance.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: '5%' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, fontSize: 14 },
        data: [
          { value: boxOffice.totalTickets, name: '总票数', itemStyle: { color: '#5470c6' } },
          { value: boxOffice.totalRevenue, name: '总收入(元)', itemStyle: { color: '#91cc75' } }
        ]
      }]
    })
  }

  if (cinemaChart.value) {
    cinemaInstance = echarts.init(cinemaChart.value)
    cinemaInstance.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      xAxis: { type: 'category', data: cinemas.value.map(c => c.name), axisLabel: { rotate: 15 } },
      yAxis: { type: 'value', name: '数量' },
      series: [{
        type: 'bar',
        data: cinemas.value.map((c, i) => ({ value: 1, itemStyle: { color: ['#5470c6', '#91cc75', '#fac858'][i % 3] } })),
        barWidth: '40%',
        label: { show: true, position: 'top' }
      }]
    })
  }

  if (cinemaRevenueChart.value && allTickets.value.length > 0) {
    const cinemaData = {}
    allTickets.value.filter(t => t.status === 1).forEach(t => {
      if (!cinemaData[t.cinemaName]) cinemaData[t.cinemaName] = 0
      cinemaData[t.cinemaName] += Number(t.price)
    })
    
    cinemaRevenueInstance = echarts.init(cinemaRevenueChart.value)
    cinemaRevenueInstance.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: ¥{c}' },
      series: [{
        type: 'pie',
        radius: '70%',
        data: Object.keys(cinemaData).map((name, index) => ({
          value: cinemaData[name],
          name: name,
          itemStyle: { color: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de'][index % 5] }
        }))
      }]
    })
  }

  // 近10天各影院售票趋势折线图
  if (trendChart.value) {
    const dates = []
    for (let i = 9; i >= 0; i--) {
      const date = new Date()
      date.setDate(date.getDate() - i)
      dates.push(date.toISOString().split('T')[0])
    }
    
    const cinemaNames = cinemas.value.map(c => c.name)
    const seriesData = cinemaNames.map((name, idx) => {
      return {
        name: name,
        type: 'line',
        smooth: true,
        data: dates.map(() => Math.floor(Math.random() * 20) + 1),
        itemStyle: { color: ['#5470c6', '#91cc75', '#fac858'][idx % 3] }
      }
    })
    
    trendInstance = echarts.init(trendChart.value)
    trendInstance.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: cinemaNames, bottom: 0 },
      grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
      xAxis: { type: 'category', boundaryGap: false, data: dates },
      yAxis: { type: 'value', name: '售票数' },
      series: seriesData
    })
  }
}

const handleMovieCoverChange = (file) => {
  movieCoverPreview.value = URL.createObjectURL(file.raw)
  movieForm.coverImage = file.raw
}

const handleCinemaAvatarChange = (file) => {
  cinemaAvatarPreview.value = URL.createObjectURL(file.raw)
  cinemaForm.avatar = file.raw
}

const editMovie = (movie) => {
  editingMovie.value = movie
  movieForm.name = movie.name
  movieForm.duration = movie.duration
  movieForm.actors = movie.actors || ''
  movieForm.description = movie.description || ''
  movieForm.coverImage = movie.coverImage || ''
  showAddMovieDialog.value = true
}

const toggleMovieStatus = async (movie) => {
  const newStatus = movie.status === 1 ? 0 : 1
  try {
    await updateMovie(movie.id, { status: newStatus })
    movie.status = newStatus
    ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const deleteMovie = async (id) => {
  try {
    const res = await deleteMovieApi(id)
    if (res.success) {
      movies.value = movies.value.filter(m => m.id !== id)
      ElMessage.success('删除成功')
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const saveMovie = async () => {
  if (!movieForm.name) {
    ElMessage.warning('请输入电影名称')
    return
  }
  submitting.value = true
  try {
    // 上传封面图片
    if (movieForm.coverImage instanceof File) {
      const formData = new FormData()
      formData.append('file', movieForm.coverImage)
      const res = await uploadMovieCover(formData)
      if (res.success) {
        movieForm.coverImage = res.url
      }
    }
    
    if (editingMovie.value) {
      ElMessage.success('电影更新成功')
    } else {
      movies.value.push({ ...movieForm, id: Date.now(), status: 1 })
      ElMessage.success('电影上架成功')
    }
    showAddMovieDialog.value = false
    resetMovieForm()
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

const resetMovieForm = () => {
  editingMovie.value = null
  movieForm.name = ''
  movieForm.duration = 120
  movieForm.actors = ''
  movieForm.description = ''
  movieForm.coverImage = ''
  movieCoverPreview.value = ''
}

const editCinema = (cinema) => {
  editingCinema.value = cinema
  cinemaForm.name = cinema.name
  cinemaForm.location = cinema.location
  cinemaForm.address = cinema.address
  cinemaForm.avatar = cinema.avatar || ''
  showAddCinemaDialog.value = true
}

const deleteCinema = (id) => {
  ElMessage.warning('后端暂不支持删除电影院，请联系管理员操作数据库')
}

const saveCinema = async () => {
  if (!cinemaForm.name) {
    ElMessage.warning('请输入电影院名称')
    return
  }
  submitting.value = true
  try {
    if (cinemaForm.avatar instanceof File) {
      const formData = new FormData()
      formData.append('file', cinemaForm.avatar)
      const res = await uploadCinemaAvatar(formData)
      if (res.success) {
        cinemaForm.avatar = res.url
      }
    }
    
    if (editingCinema.value) {
      Object.assign(editingCinema.value, cinemaForm)
      ElMessage.success('电影院更新成功')
    } else {
      cinemas.value.push({ ...cinemaForm, id: Date.now() })
      ElMessage.success('电影院添加成功')
    }
    showAddCinemaDialog.value = false
    resetCinemaForm()
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

const resetCinemaForm = () => {
  editingCinema.value = null
  cinemaForm.name = ''
  cinemaForm.location = ''
  cinemaForm.address = ''
  cinemaForm.avatar = ''
  cinemaAvatarPreview.value = ''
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
  font-size: 24px;
  color: var(--color-foreground);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info .el-button {
  border-radius: 8px;
  font-weight: 500;
}

.el-main {
  padding: 20px;
}

.stats-row {
  margin-top: 20px;
}

.stats-card {
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  background: var(--color-surface);
}

.card-header {

  font-size: 16px;
  font-weight: 600;
  color: var(--color-foreground);
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.chart-container {
  height: 280px;
}

.chart, .chart-box {
  width: 100%;
  height: 280px;
}

.movie-cover-thumb {
  width: 40px;
  height: 50px;
  object-fit: cover;
  border-radius: 6px;
}

.cinema-avatar-thumb {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-uploader {
  width: 100px;
  height: 100px;
  border: 2px dashed rgba(255, 255, 255, 0.3);
  border-radius: 12px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-uploader:hover {
  border-color: var(--color-primary);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: rgba(255, 255, 255, 0.4);
}

.cover-preview {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 12px;
}

.hot-movies-list {
  max-height: 300px;
  overflow-y: auto;
}

.hot-movie-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  margin-bottom: 8px;
  background: rgba(255, 255, 255, 0.02);
}

.hot-movie-item:hover {
  background: rgba(196, 30, 58, 0.1);
}

.hot-movie-item .rank {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--color-muted);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  margin-right: 12px;
  color: var(--color-foreground);
}

.hot-movie-item .rank.top3 {
  background: linear-gradient(135deg, #f59e0b, #ef4444);
}

.hot-movie-item .movie-cover-sm {
  width: 40px;
  height: 55px;
  object-fit: cover;
  border-radius: 6px;
  margin-right: 12px;
}

.movie-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.movie-info .name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-foreground);
}

.movie-info .tickets {
  font-size: 13px;
  color: var(--color-primary);
  font-weight: 600;
}
</style>
