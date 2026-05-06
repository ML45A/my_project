<template>
  <el-card class="movie-card" :body-style="{ padding: '0px' }" @click="handleClick">
    <div class="movie-cover">
      <img :src="movie.coverImage || '/default-movie.jpg'" class="image" />
    </div>
    <div class="movie-info">
      <h3 class="movie-title">{{ movie.name }}</h3>
      <div class="movie-meta">
        <el-tag size="small">{{ movie.duration }}分钟</el-tag>
      </div>
    </div>
  </el-card>

  <el-dialog v-model="dialogVisible" title="选择场次" width="900px" @close="handleClose">
    <div class="movie-detail" v-if="movie">
      <el-row :gutter="20">
        <el-col :span="6">
          <img :src="movie.coverImage || '/default-movie.jpg'" class="detail-cover" />
        </el-col>
        <el-col :span="18">
          <h2>{{ movie.name }}</h2>
          <p class="description">{{ movie.description || '暂无简介' }}</p>
          <p class="actors"><strong>演员：</strong>{{ movie.actors || '暂无信息' }}</p>
          <p><strong>时长：</strong>{{ movie.duration }}分钟</p>
        </el-col>
      </el-row>
      
      <el-divider />
      
      <h3>选择电影院和场次</h3>
      <el-form :model="scheduleForm" inline>
        <el-form-item label="电影院">
          <el-select v-model="scheduleForm.cinemaId" placeholder="选择电影院" @change="handleCinemaChange" style="width: 200px">
            <el-option v-for="c in cinemas" :key="c.id" :label="c.name" :value="c.id">
              <div class="cinema-option">
                <img v-if="c.avatar" :src="c.avatar" class="cinema-avatar" />
                <span>{{ c.name }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="放映日期">
          <el-date-picker v-model="scheduleForm.date" type="date" placeholder="选择日期" @change="loadSchedules" value-format="YYYY-MM-DD" style="width: 150px" />
        </el-form-item>
      </el-form>
      
      <el-table :data="filteredSchedules" v-loading="scheduleLoading" v-if="scheduleForm.cinemaId">
        <el-table-column prop="movieName" label="电影" width="120" />
        <el-table-column prop="hall" label="放映厅" width="100" />
        <el-table-column label="放映时间" width="160">
          <template #default="scope">{{ formatDateTime(scope.row.showTime) }}</template>
        </el-table-column>
        <el-table-column prop="price" label="票价" width="100">
          <template #default="scope">
            <el-tag type="success">¥{{ scope.row.price }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleSelectSchedule(scope.row)">选座购票</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </el-dialog>

  <SeatSelector v-model="seatVisible" :schedule="selectedSchedule" @success="handleBuySuccess" />
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { VideoPlay } from '@element-plus/icons-vue'
import { getCinemaList, getSchedules, buyTicketsBatch } from '../api'
import { formatDateTime } from '../utils'
import SeatSelector from './SeatSelector.vue'

const props = defineProps({
  movie: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['refresh'])

const dialogVisible = ref(false)
const seatVisible = ref(false)
const scheduleLoading = ref(false)
const cinemas = ref([])
const schedules = ref([])
const selectedSchedule = ref(null)

const scheduleForm = reactive({
  cinemaId: null,
  date: null
})

const filteredSchedules = computed(() => {
  if (!scheduleForm.cinemaId || !scheduleForm.date) return []
  return schedules.value.filter(s => 
    s.cinemaId === scheduleForm.cinemaId && 
    s.showTime.startsWith(scheduleForm.date)
  )
})

const handleClick = () => {
  dialogVisible.value = true
  loadCinemas()
}

const handleClose = () => {
  scheduleForm.cinemaId = null
  scheduleForm.date = null
  schedules.value = []
}

const loadCinemas = async () => {
  try {
    const res = await getCinemaList()
    cinemas.value = res
  } catch (error) {
    console.error(error)
  }
}

const handleCinemaChange = () => {
  scheduleForm.date = null
  schedules.value = []
}

const loadSchedules = async () => {
  if (!scheduleForm.cinemaId || !scheduleForm.date) return
  scheduleLoading.value = true
  try {
    const res = await getSchedules({ movieId: props.movie.id })
    schedules.value = res
  } catch (error) {
    console.error(error)
  } finally {
    scheduleLoading.value = false
  }
}

const handleSelectSchedule = (schedule) => {
  selectedSchedule.value = schedule
  seatVisible.value = true
}

const handleBuySuccess = () => {
  dialogVisible.value = false
  seatVisible.value = false
  emit('refresh')
}
</script>

<style scoped>
.movie-card {
  cursor: pointer;
  transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  border-radius: 20px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.05);
  border: 2px solid transparent;
  position: relative;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  animation: cardAppear 0.6s ease-out;
  animation-delay: calc(var(--index) * 0.1s);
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

.movie-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(180deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.1));
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: 0;
}

.movie-card:hover::before {
  opacity: 1;
}

.movie-card:hover {
  transform: translateY(-15px);
  box-shadow: 0 25px 60px rgba(102, 126, 234, 0.4);
  border-color: rgba(102, 126, 234, 0.6);
  z-index: 10;
}

.movie-card :deep(.el-card__body) {
  padding: 0;
}

.movie-cover {
  position: relative;
  width: 100%;
  height: 280px;
  overflow: hidden;
  z-index: 1;
}

.movie-cover .image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.movie-card:hover .movie-cover .image {
  transform: scale(1.1) rotate(2deg);
}

.movie-info {
  padding: 18px 15px;
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(10px);
  z-index: 1;
  position: relative;
}

.movie-title {
  margin: 0 0 10px 0;
  font-size: 16px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: #fff;
  font-weight: 700;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
  transition: all 0.3s ease;
}

.movie-card:hover .movie-title {
  transform: translateX(5px);
}

.movie-meta {
  display: flex;
  gap: 10px;
}

.movie-meta .el-tag {
  font-size: 12px;
  font-weight: 700;
  border-radius: 12px;
  padding: 4px 12px;
  transition: all 0.3s ease;
}

.movie-meta .el-tag:hover {
  transform: scale(1.05);
}

.detail-cover {
  width: 100%;
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.4);
  transition: all 0.4s ease;
  position: relative;
  overflow: hidden;
}

.detail-cover::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3), rgba(118, 75, 162, 0.3));
  opacity: 0;
  transition: opacity 0.3s ease;
}

.detail-cover:hover::before {
  opacity: 1;
}

.detail-cover:hover {
  transform: scale(1.05);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.5);
}

.description {
  color: rgba(255, 255, 255, 0.8);
  margin: 15px 0;
  line-height: 1.6;
  font-size: 14px;
  padding: 0 15px;
}

.actors {
  color: rgba(255, 255, 255, 0.7);
  padding: 0 15px;
  font-size: 14px;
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
  transition: all 0.3s ease;
}

.cinema-avatar:hover {
  transform: scale(1.15);
  border-color: #667eea;
}

:deep(.el-dialog) {
  border-radius: 24px;
  box-shadow: 0 30px 80px rgba(0, 0, 0, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
  background: rgba(20, 20, 40, 0.95);
}

:deep(.el-dialog__header) {
  background: linear-gradient(90deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
  border-radius: 24px 24px 0 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 30px;
}

:deep(.el-dialog__title) {
  color: #fff;
  font-weight: 700;
  font-size: 22px;
}

:deep(.el-dialog__body) {
  color: rgba(255, 255, 255, 0.9);
  padding: 30px;
}

:deep(.el-dialog__footer) {
  background: linear-gradient(90deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
  border-radius: 0 0 24px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 30px;
}

:deep(.el-form) {
  padding: 0 20px;
}

:deep(.el-form-item) {
  margin-bottom: 25px;
}

:deep(.el-form-item__label) {
  color: rgba(255, 255, 255, 0.9);
  font-weight: 700;
}

:deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
  border-color: rgba(102, 126, 234, 0.5);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.3);
}

:deep(.el-input__wrapper.is-focus) {
  border-color: #667eea;
  box-shadow: 0 6px 25px rgba(102, 126, 234, 0.4);
}

:deep(.el-input__inner) {
  color: #fff;
}

:deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.4);
}

:deep(.el-table) {
  border-radius: 16px;
  overflow: hidden;
  background: transparent !important;
  margin-top: 20px;
}

:deep(.el-table th.el-table__cell) {
  background: linear-gradient(90deg, rgba(102, 126, 234, 0.25), rgba(118, 75, 162, 0.25)) !important;
  color: #fff !important;
  font-weight: 700;
  border-bottom: 2px solid rgba(102, 126, 234, 0.4);
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.5);
}

:deep(.el-table td.el-table__cell) {
  color: rgba(255, 255, 255, 0.95) !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  background: transparent !important;
}

:deep(.el-table__body tr.el-table__row) {
  background: transparent !important;
}

:deep(.el-table__body tr:hover > td) {
  background: rgba(102, 126, 234, 0.2) !important;
}

:deep(.el-table__empty-text) {
  color: rgba(255, 255, 255, 0.7) !important;
}

:deep(.el-table__empty-block) {
  background: transparent !important;
}

:deep(.el-table--border::after),
:deep(.el-table--border::before),
:deep(.el-table--group::after),
:deep(.el-table--group::before) {
  background: rgba(255, 255, 255, 0.1) !important;
}

:deep(.el-table--border) {
  border: 1px solid rgba(255, 255, 255, 0.1);
}

:deep(.el-table--border td) {
  border-right: 1px solid rgba(255, 255, 255, 0.05);
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  font-weight: 700;
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
}

:deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  box-shadow: 0 8px 30px rgba(102, 126, 234, 0.5);
  transform: translateY(-2px);
}

:deep(.el-button--primary:active) {
  transform: translateY(0);
}

:deep(.el-button--danger) {
  background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
  border: none;
  border-radius: 12px;
  font-weight: 700;
  box-shadow: 0 6px 20px rgba(255, 107, 107, 0.4);
  transition: all 0.3s ease;
}

:deep(.el-button--danger:hover) {
  box-shadow: 0 8px 30px rgba(255, 107, 107, 0.5);
  transform: translateY(-2px);
}

:deep(.el-dialog__headerbtn .el-dialog__close) {
  color: rgba(255, 255, 255, 0.7);
  transition: all 0.3s ease;
}

:deep(.el-dialog__headerbtn .el-dialog__close:hover) {
  color: #667eea;
  transform: rotate(90deg);
}

:deep(.el-divider) {
  border-color: rgba(255, 255, 255, 0.1);
  margin: 25px 0;
}

:deep(.el-divider__text) {
  color: rgba(255, 255, 255, 0.6);
  font-weight: 600;
}

:deep(.el-select) {
  background: rgba(255, 255, 255, 0.05);
}

:deep(.el-select .el-input__wrapper) {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

:deep(.el-select-dropdown) {
  background: rgba(30, 30, 50, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.5);
}

:deep(.el-select-dropdown__item) {
  color: rgba(255, 255, 255, 0.9);
  transition: all 0.3s ease;
}

:deep(.el-select-dropdown__item:hover) {
  background: rgba(102, 126, 234, 0.2);
  color: #667eea;
}

:deep(.el-select-dropdown__item.selected) {
  color: #667eea;
  font-weight: 700;
}

:deep(.el-tag) {
  border-radius: 12px;
  padding: 6px 14px;
  font-weight: 700;
}

:deep(.el-tag--success) {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2));
  border-color: rgba(102, 126, 234, 0.4);
  color: #fff;
}

:deep(.el-tag--success:hover) {
  transform: scale(1.05);
}

:deep(.el-empty) {
  color: rgba(255, 255, 255, 0.6);
}

:deep(.el-empty__description) {
  color: rgba(255, 255, 255, 0.6);
}
</style>
