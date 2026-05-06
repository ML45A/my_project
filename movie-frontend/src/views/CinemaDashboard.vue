<template>
  <div class="dashboard-container">
    <el-container>
      <el-header>
        <div class="header-content">
          <div class="cinema-info">
            <el-avatar :size="40" :src="userAvatar" @click="showAvatarDialog = true" style="cursor: pointer" />
            <h2>{{ cinemaInfo.name }} 后台</h2>
          </div>
          <div class="user-info">
            <el-button type="primary" size="small" @click="activeTab = 'schedule'">排期管理</el-button>
            <el-button type="success" size="small" @click="activeTab = 'hall'">影厅管理</el-button>
            <el-button type="info" size="small" @click="activeTab = 'stats'">票房统计</el-button>
            <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
          </div>
        </div>
      </el-header>
      <el-main style="max-width: 100%; padding: 20px;">
        <!-- 票房统计 -->
        <div v-show="activeTab === 'stats'">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-card class="stats-card stats-card-highlight">
                <div class="stat-item">
                  <div class="stat-icon">🎫</div>
                  <div class="stat-value">{{ boxOffice.totalTickets }}</div>
                  <div class="stat-label">总票数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stats-card stats-card-highlight">
                <div class="stat-item">
                  <div class="stat-icon">💰</div>
                  <div class="stat-value">¥{{ boxOffice.totalRevenue }}</div>
                  <div class="stat-label">总收入</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stats-card stats-card-highlight">
                <div class="stat-item">
                  <div class="stat-icon">📈</div>
                  <div class="stat-value">{{ recentTickets.length }}</div>
                  <div class="stat-label">近期订单</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
          
          <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :span="24">
              <el-card class="stats-card">
                <template #header>
                  <div class="card-header">📈 票房趋势</div>
                </template>
                <div ref="trendChart" class="chart"></div>
              </el-card>
            </el-col>
          </el-row>
          
          <el-card class="stats-card" style="margin-top: 20px">
            <template #header>
              <div class="card-header">🎫 近期售票记录</div>
            </template>
            <el-table :data="recentTickets" stripe v-loading="loading">
              <el-table-column prop="movieName" label="电影" min-width="100" align="center" />
              <el-table-column prop="hall" label="放映厅" width="90" align="center" />
              <el-table-column label="放映时间" min-width="150" align="center">
                <template #default="scope">{{ formatDateTime(scope.row.showTime) }}</template>
              </el-table-column>
              <el-table-column prop="seatNumber" label="座位号" width="100" align="center" />
              <el-table-column prop="price" label="票价" width="90" align="center" />
              <el-table-column label="用户" min-width="100" align="right">
                <template #default="scope">{{ scope.row.nickname || scope.row.username || '用户' + scope.row.userId }}</template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>

        <!-- 排期管理 -->
        <div v-show="activeTab === 'schedule'">
          <el-card class="stats-card">
            <template #header>
              <div class="card-header">
                <span>📅 排期管理</span>
                <el-button type="primary" size="small" @click="showAddScheduleDialog = true">添加排期</el-button>
              </div>
            </template>
            <el-table :data="schedules" stripe v-loading="loading" style="width: 100%">
              <el-table-column prop="movieName" label="电影" min-width="150" />
              <el-table-column prop="hall" label="放映厅" min-width="120" />
              <el-table-column label="放映时间" min-width="180">
                <template #default="scope">{{ formatDateTime(scope.row.showTime) }}</template>
              </el-table-column>
              <el-table-column prop="price" label="票价" min-width="120">
                <template #default="scope">
                  <el-tag type="success">¥{{ scope.row.price }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="totalSeats" label="座位数" min-width="100" />
              <el-table-column label="操作" min-width="100" fixed="right">
                <template #default="scope">
                  <el-button type="danger" round size="small" @click="deleteScheduleFn(scope.row.id)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>

        <!-- 影厅管理 -->
        <div v-show="activeTab === 'hall'">
          <el-card class="stats-card">
            <template #header>
              <div class="card-header">
                <span>🏠 影厅管理</span>
                <el-button type="primary" size="small" @click="showAddHallDialog = true">添加影厅</el-button>
              </div>
            </template>
            <el-table :data="halls" stripe v-loading="loading" style="width: 100%">
              <el-table-column prop="name" label="影厅名称" min-width="200" />
              <el-table-column prop="seats" label="座位数" min-width="150" />
              <el-table-column label="操作" min-width="120" fixed="right" align="right">
                <template #default="scope">
                  <el-button type="danger" round size="small" @click="deleteHall(scope.row.name)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </el-main>
    </el-container>

    <el-dialog v-model="showAvatarDialog" title="更换头像" width="400px">
      <UserAvatar v-model="userAvatar" />
    </el-dialog>

    <!-- 添加排期对话框 -->
    <el-dialog v-model="showAddScheduleDialog" title="添加排期" width="500px">
      <el-form :model="scheduleForm" label-width="80px">
        <el-form-item label="电影">
          <el-select v-model="scheduleForm.movieId" placeholder="选择电影" style="width: 100%">
            <el-option v-for="m in movies" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="放映厅">
          <el-select v-model="scheduleForm.hall" placeholder="选择影厅" style="width: 100%">
            <el-option v-for="h in halls" :key="h.name" :label="h.name" :value="h.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="放映时间">
          <el-date-picker v-model="scheduleForm.showTime" type="datetime" placeholder="选择时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="票价">
          <el-input-number v-model="scheduleForm.price" :min="0" :step="5" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddScheduleDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAddSchedule" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 添加影厅对话框 -->
    <el-dialog v-model="showAddHallDialog" title="添加影厅" width="500px">
      <el-form :model="hallForm" label-width="80px">
        <el-form-item label="影厅名称">
          <el-input v-model="hallForm.name" placeholder="如：1号厅、VIP厅" />
        </el-form-item>
        <el-form-item label="座位数">
          <el-input-number v-model="hallForm.seats" :min="1" :max="500" style="width: 100%" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="hallForm.type" placeholder="选择类型" style="width: 100%">
            <el-option label="普通" value="普通" />
            <el-option label="VIP" value="VIP" />
            <el-option label="IMAX" value="IMAX" />
            <el-option label="4DX" value="4DX" />
          </el-select>
        </el-form-item>
        <el-form-item label="基础票价">
          <el-input-number v-model="hallForm.price" :min="0" :step="5" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddHallDialog = false">取消</el-button>
        <el-button type="primary" @click="addHall" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getSchedules, getCinemaList, getMovieList, getCinemaBoxOffice, getCinemaTickets, getUserInfo, getCinemaHalls, addCinemaHall, deleteCinemaHall, deleteSchedule, addSchedule, getRevenueTrend } from '../api'
import { formatDateTime } from '../utils'
import { useUserStore } from '../stores/user'
import UserAvatar from '../components/UserAvatar.vue'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('stats')
const userAvatar = ref('')
const showAvatarDialog = ref(false)
const loading = ref(false)
const submitting = ref(false)

const cinemaInfo = ref({})
const movies = ref([])
const schedules = ref([])
const halls = ref([])
const recentTickets = ref([])

const boxOffice = reactive({
  totalTickets: 0,
  totalRevenue: 0
})

const showAddScheduleDialog = ref(false)
const showAddHallDialog = ref(false)

const scheduleForm = reactive({
  movieId: null,
  hall: null,
  showTime: null,
  price: 50
})

const hallForm = reactive({
  name: '',
  seats: 100,
  type: '普通',
  price: 50
})

let trendInstance = null
const trendChart = ref(null)

const currentCinemaId = computed(() => {
  return userStore.cinemaId || 1
})

onMounted(async () => {
  await Promise.all([
    loadUserInfo(), loadCinemaInfo(), loadMovies(), loadSchedules(),
    loadHalls(), loadBoxOffice(), loadRecentTickets(), loadRevenueTrend()
  ])
  setTimeout(() => { initCharts() }, 500)
})

const loadHalls = async () => {
  try {
    const res = await getCinemaHalls()
    halls.value = res || []
  } catch (error) {
    console.error(error)
  }
}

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

const loadCinemaInfo = async () => {
  try {
    const res = await getCinemaList()
    const cinema = res.find(c => c.id === currentCinemaId.value)
    if (cinema) {
      cinemaInfo.value = cinema
    }
  } catch (error) {
    console.error(error)
  }
}

const loadMovies = async () => {
  try {
    const res = await getMovieList()
    movies.value = res
  } catch (error) {
    console.error(error)
  }
}

const loadSchedules = async () => {
  loading.value = true
  try {
    const res = await getSchedules({ cinemaId: currentCinemaId.value })
    schedules.value = res
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadBoxOffice = async () => {
  try {
    const res = await getCinemaBoxOffice()
    boxOffice.totalTickets = res.totalTickets || 0
    boxOffice.totalRevenue = res.totalRevenue || 0
  } catch (error) {
    console.error(error)
  }
}

const loadRecentTickets = async () => {
  try {
    const res = await getCinemaTickets()
    recentTickets.value = (res.tickets || []).slice(0, 10)
  } catch (error) {
    console.error(error)
  }
}

const trendData = ref([])

const loadRevenueTrend = async () => {
  try {
    const res = await getRevenueTrend()
    trendData.value = res || []
  } catch (error) {
    console.error(error)
  }
}

const initCharts = () => {
  if (trendChart.value) {
    const dates = trendData.value.map(item => {
      const d = new Date(item.date)
      return d.toLocaleDateString('zh-CN', { month: 'numeric', day: 'numeric' })
    })
    
    const revenueData = trendData.value.map(item => item.revenue || 0)
    const ticketsData = trendData.value.map(item => item.tickets || 0)
    
    trendInstance = echarts.init(trendChart.value)
    trendInstance.setOption({
      tooltip: { 
        trigger: 'axis',
        backgroundColor: 'rgba(255,255,255,0.95)',
        borderColor: '#C41E3A',
        borderWidth: 1,
        textStyle: { color: '#333' }
      },
      legend: {
        data: ['票房(元)', '票数'],
        bottom: 0,
        textStyle: { color: '#666' }
      },
      grid: { left: '3%', right: '3%', bottom: '15%', top: '15%', containLabel: true },
      xAxis: { 
        type: 'category', 
        data: dates,
        axisLine: { lineStyle: { color: '#ddd' } },
        axisLabel: { color: '#666' }
      },
      yAxis: [
        { 
          type: 'value', 
          name: '票房(元)',
          axisLine: { show: false },
          splitLine: { lineStyle: { color: '#eee' } },
          axisLabel: { color: '#666' }
        },
        { 
          type: 'value', 
          name: '票数',
          axisLine: { show: false },
          splitLine: { show: false },
          axisLabel: { color: '#666' }
        }
      ],
      series: [
        {
          name: '票房(元)',
          type: 'line',
          smooth: true,
          data: revenueData,
          lineStyle: { color: '#C41E3A', width: 3 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(102, 126, 234, 0.4)' },
              { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
            ])
          },
          itemStyle: { color: '#C41E3A' },
          label: { show: true, position: 'top', formatter: '¥{c}' }
        },
        {
          name: '票数',
          type: 'line',
          yAxisIndex: 1,
          smooth: true,
          data: ticketsData,
          lineStyle: { color: '#ffa502', width: 3 },
          itemStyle: { color: '#ffa502' },
          label: { show: true, position: 'top' }
        }
      ]
    })
  }
}

const handleAddSchedule = async () => {
  if (!scheduleForm.movieId || !scheduleForm.hall || !scheduleForm.showTime) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  let showTimeStr = scheduleForm.showTime
  if (scheduleForm.showTime instanceof Date) {
    const y = scheduleForm.showTime.getFullYear()
    const m = String(scheduleForm.showTime.getMonth() + 1).padStart(2, '0')
    const d = String(scheduleForm.showTime.getDate()).padStart(2, '0')
    const h = String(scheduleForm.showTime.getHours()).padStart(2, '0')
    const min = String(scheduleForm.showTime.getMinutes()).padStart(2, '0')
    const s = String(scheduleForm.showTime.getSeconds()).padStart(2, '0')
    showTimeStr = `${y}-${m}-${d} ${h}:${min}:${s}`
  }
  
  submitting.value = true
  try {
    const res = await addSchedule({
      movieId: scheduleForm.movieId,
      hall: scheduleForm.hall,
      showTime: showTimeStr,
      price: scheduleForm.price,
      totalSeats: 100
    })
    if (res && res.success) {
      ElMessage.success('排期添加成功')
      showAddScheduleDialog.value = false
      await loadSchedules()
    } else {
      ElMessage.error(res?.message || '添加失败')
    }
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '添加失败')
  } finally {
    submitting.value = false
  }
}

const deleteScheduleFn = async (id) => {
  try {
    const res = await deleteSchedule(id)
    if (res.success) {
      ElMessage.success('删除成功')
      await loadSchedules()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    console.error('删除错误:', error)
    ElMessage.error('删除失败')
  }
}

const addHall = async () => {
  if (!hallForm.name) {
    ElMessage.warning('请填写影厅名称')
    return
  }
  
  try {
    const res = await addCinemaHall({
      name: hallForm.name,
      seats: hallForm.seats || 100,
      type: hallForm.type || '普通'
    })
    
    if (res.success) {
      ElMessage.success('添加成功')
      showAddHallDialog.value = false
      hallForm.name = ''
      hallForm.seats = 100
      hallForm.type = '普通'
      await loadHalls()
    } else {
      ElMessage.error(res.message || '添加失败')
    }
  } catch (error) {
    console.error('添加影厅错误:', error)
    ElMessage.error('添加失败')
  }
}

const deleteHall = async (name) => {
  try {
    const res = await deleteCinemaHall(name)
    if (res.success) {
      ElMessage.success('删除成功')
      await loadHalls()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    ElMessage.error('删除失败')
  }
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

.cinema-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.cinema-logo {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid var(--color-primary);
}

.header-content h2 {
  margin: 0;
  font-size: 22px;
  color: var(--color-foreground);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-info .el-button {
  border-radius: 8px;
  font-weight: 500;
}

.el-main {
  padding: 20px;
}

.stats-card {
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  margin-bottom: 20px;
  background: var(--color-surface);
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-foreground);
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.stats-card-highlight {
  text-align: center;
}

.stats-card-highlight .stat-item {
  padding: 20px;
}

.stats-card-highlight .stat-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.stats-card-highlight .stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-primary);
}

.stats-card-highlight .stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.chart {
  width: 100%;
  height: 280px;
}

</style>
