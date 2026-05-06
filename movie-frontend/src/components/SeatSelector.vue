<template>
  <el-dialog v-model="visible" title="选择座位" width="700px" @close="handleClose" :close-on-click-modal="false">
    <div class="seat-container">
      <div class="screen">荧幕中心</div>
      
      <div class="seat-grid">
        <div v-for="(row, rowIndex) in rows" :key="row" class="seat-row">
          <span class="row-label">{{ row }}</span>
          <div 
            v-for="col in cols.slice(0, getSeatCountForRow(rowIndex))" 
            :key="col" 
            class="seat" 
            :class="getSeatClass(row + col)"
            @click="toggleSeat(row + col)"
          >
            {{ col }}
          </div>
        </div>
      </div>
      
      <div class="legend">
        <div class="legend-item">
          <span class="seat available"></span>
          <span>可选</span>
        </div>
        <div class="legend-item">
          <span class="seat selected"></span>
          <span>已选</span>
        </div>
        <div class="legend-item">
          <span class="seat occupied"></span>
          <span>已售</span>
        </div>
      </div>
    </div>

    <div class="order-info">
      <div class="info-item">
        <span>电影：</span>
        <strong>{{ schedule?.movieName }}</strong>
      </div>
      <div class="info-item">
        <span>影院：</span>
        <strong>{{ schedule?.cinemaName }}</strong>
      </div>
      <div class="info-item">
        <span>放映厅：</span>
        <strong>{{ schedule?.hall }}</strong>
      </div>
      <div class="info-item">
        <span>时间：</span>
        <strong>{{ formatDateTime(schedule?.showTime) }}</strong>
      </div>
      <div class="info-item">
        <span>票价：</span>
        <strong class="price">¥{{ schedule?.price }} × {{ selectedSeats.length }}</strong>
      </div>
      <div class="info-item total">
        <span>总价：</span>
        <strong class="total-price">¥{{ totalPrice }}</strong>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleConfirm" :loading="loading" :disabled="selectedSeats.length === 0">
        确认购票
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { buyTicketsBatch, getMyTickets, getSoldSeats } from '../api'
import { formatDateTime } from '../utils'

const props = defineProps({
  modelValue: Boolean,
  schedule: Object
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const loading = ref(false)
const selectedSeats = ref([])
const occupiedSeats = ref([])

const SEATS_PER_ROW = 10

const rows = computed(() => {
  const totalSeats = props.schedule?.totalSeats || 100
  const rowCount = Math.ceil(totalSeats / SEATS_PER_ROW)
  const rowLabels = []
  for (let i = 0; i < rowCount; i++) {
    rowLabels.push(String.fromCharCode(65 + i))
  }
  return rowLabels
})

const cols = computed(() => {
  return Array.from({ length: SEATS_PER_ROW }, (_, i) => i + 1)
})

const getSeatCountForRow = (rowIndex) => {
  const totalSeats = props.schedule?.totalSeats || 100
  const seatsPerRow = SEATS_PER_ROW
  if (rowIndex === Math.ceil(totalSeats / seatsPerRow) - 1) {
    const remainingSeats = totalSeats % seatsPerRow
    return remainingSeats || seatsPerRow
  }
  return seatsPerRow
}

const totalPrice = computed(() => {
  if (!props.schedule?.price) return 0
  return props.schedule.price * selectedSeats.value.length
})

const getSeatClass = (seat) => {
  if (occupiedSeats.value.includes(seat)) return 'occupied'
  if (selectedSeats.value.includes(seat)) return 'selected'
  return 'available'
}

const toggleSeat = (seat) => {
  if (occupiedSeats.value.includes(seat)) {
    ElMessage.warning('该座位已售出')
    return
  }
  
  const index = selectedSeats.value.indexOf(seat)
  if (index > -1) {
    selectedSeats.value.splice(index, 1)
  } else {
    selectedSeats.value.push(seat)
  }
}

const loadOccupiedSeats = async () => {
  try {
    const res = await getSoldSeats(props.schedule?.id)
    occupiedSeats.value = res || []
  } catch (error) {
    console.error(error)
  }
}

const handleConfirm = async () => {
  if (selectedSeats.value.length === 0) {
    ElMessage.warning('请选择座位')
    return
  }
  
  loading.value = true
  try {
    const res = await buyTicketsBatch({
      scheduleId: props.schedule.id,
      seatNumbers: selectedSeats.value
    })
    
    if (res.success) {
      ElMessage.success('购票成功')
      emit('success')
      handleClose()
    } else {
      ElMessage.error(res.message || '购票失败')
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleClose = () => {
  selectedSeats.value = []
  occupiedSeats.value = []
  visible.value = false
}

watch(() => props.schedule, (val) => {
  if (val) {
    loadOccupiedSeats()
  }
})

watch(() => props.modelValue, (val) => {
  if (val && props.schedule) {
    loadOccupiedSeats()
  }
})
</script>

<style scoped>
.seat-container {
  padding: 25px;
}

.screen {
  width: 80%;
  margin: 0 auto 30px;
  padding: 15px 25px;
  background: linear-gradient(180deg, #333 0%, #555 100%);
  border-radius: 50% 50% 0 0;
  text-align: center;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.3em;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
  position: relative;
  overflow: hidden;
}

.screen::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(90deg, rgba(196, 30, 58, 0.15), rgba(139, 0, 0, 0.15));
}

@keyframes screenShine {
  0%, 100% {
    opacity: 0.3;
  }
  50% {
    opacity: 0.6;
  }
}

.seat-grid {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: center;
}

.seat-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.row-label {
  width: 30px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
  font-weight: 600;
}

.seat {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px 8px 10px 10px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 700;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
  position: relative;
  overflow: hidden;
}

.seat::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.3), transparent);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.seat:hover::before {
  opacity: 1;
}

.seat.available {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.2), rgba(46, 125, 50, 0.2));
  border: 2px solid rgba(76, 175, 80, 0.6);
  color: rgba(76, 175, 80, 0.9);
}

.seat.available:hover {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.3), rgba(46, 125, 50, 0.3));
  border-color: rgba(76, 175, 80, 1);
  box-shadow: 0 4px 15px rgba(76, 175, 80, 0.3);
}

.seat.selected {
  background: linear-gradient(135deg, #C41E3A 0%, #8B0000 100%);
  border: 2px solid rgba(196, 30, 58, 0.8);
  color: white;
  box-shadow: 0 0 15px rgba(196, 30, 58, 0.4);
}

.seat.occupied {
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.15), rgba(211, 47, 47, 0.15));
  border: 2px solid rgba(244, 67, 54, 0.4);
  color: rgba(244, 67, 54, 0.6);
  cursor: not-allowed;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.legend {
  display: flex;
  justify-content: center;
  gap: 35px;
  margin-top: 35px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  font-weight: 600;
}

.legend-item .seat {
  width: 38px;
  height: 38px;
  cursor: default;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.legend-item .seat.available {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.2), rgba(46, 125, 50, 0.2));
  border: 2px solid rgba(76, 175, 80, 0.6);
}

.legend-item .seat.selected {
  background: linear-gradient(135deg, #C41E3A 0%, #8B0000 100%);
  border: 2px solid rgba(196, 30, 58, 0.8);
}

.legend-item .seat.occupied {
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.15), rgba(211, 47, 47, 0.15));
  border: 2px solid rgba(244, 67, 54, 0.4);
}

.order-info {
  margin-top: 25px;
  padding: 25px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  color: rgba(255, 255, 255, 0.7);
  font-size: 15px;
  transition: all 0.3s ease;
}

.info-item:hover {
  color: rgba(255, 255, 255, 0.9);
}

.info-item .price {
  color: var(--color-accent);
  font-weight: 700;
}

.info-item.total {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  margin-top: 15px;
  padding-top: 20px;
}

.total-price {
  font-size: 32px;
  color: #ff6b6b;
  font-weight: 800;
  background: linear-gradient(135deg, #ff6b6b, #ffd700);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-size: 200% 200%;
  animation: textGradient 3s ease infinite;
  text-shadow: 0 4px 20px rgba(255, 107, 107, 0.3);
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


:deep(.el-dialog__headerbtn .el-dialog__close) {
  color: rgba(255, 255, 255, 0.7);
}

:deep(.el-dialog__headerbtn .el-dialog__close:hover) {
  color: var(--color-primary);
}
</style>
