<template>
  <div class="detail-container">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2 @click="$router.push('/user')" style="cursor: pointer">🎬 电影票务</h2>
          <div class="user-info">
            <el-avatar :size="36" :src="userAvatar" style="cursor: pointer">
              {{ username }}
            </el-avatar>
            <span>欢迎，{{ username }}</span>
            <el-button type="primary" size="small" @click="$router.push('/user')">电影</el-button>
            <el-button type="info" size="small" @click="activeTab = 'tickets'" v-if="false">我的票</el-button>
            <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
          </div>
        </div>
      </el-header>
      <el-main>
        <el-card class="detail-card" v-loading="loading">
          <div class="movie-detail" v-if="movie">
            <el-row :gutter="30">
              <el-col :span="10">
                <img :src="movie.coverImage || '/default-movie.jpg'" class="movie-cover" />
              </el-col>
              <el-col :span="14">
                <h1 class="movie-title">{{ movie.name }}</h1>
                <div class="movie-tags">
                  <el-tag :type="movie.isPreSale ? 'warning' : 'success'" size="large">
                    {{ movie.isPreSale ? '预售' : '热映中' }}
                  </el-tag>
                  <el-tag type="info" size="large">{{ movie.duration }}分钟</el-tag>
                </div>
                
                <div class="movie-section">
                  <h3>📖 简介</h3>
                  <p class="description">{{ movie.description || '暂无简介' }}</p>
                </div>
                
                <div class="movie-section">
                  <h3>🎭 演员</h3>
                  <p class="actors">{{ movie.actors || '暂无演员信息' }}</p>
                </div>
                
                <div class="movie-section" v-if="!movie.isPreSale">
                  <h3>🎟️ 购票</h3>
                  <el-form :inline="true" :model="scheduleForm">
                    <el-form-item label="电影院">
                      <el-select v-model="scheduleForm.cinemaId" placeholder="选择电影院" style="width: 200px">
                        <el-option v-for="c in cinemas" :key="c.id" :label="c.name" :value="c.id">
                          <div class="cinema-option">
                            <img :src="c.avatar || '/default-cinema.png'" class="cinema-avatar" />
                            <span>{{ c.name }}</span>
                          </div>
                        </el-option>
                      </el-select>
                    </el-form-item>
                  </el-form>
                  
                  <el-table :data="filteredSchedules" v-if="scheduleForm.cinemaId" style="width: 100%">
                    <el-table-column prop="cinemaName" label="影院" width="auot" />
                    <el-table-column prop="hall" label="放映厅" width="auot" />
                    <el-table-column label="放映时间" width="auot">
                      <template #default="scope">{{ formatDateTime(scope.row.showTime) }}</template>
                    </el-table-column>
                    <el-table-column prop="price" label="票价" width="auot">
                      <template #default="scope">
                        <el-tag type="success">¥{{ scope.row.price }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="auot">
                      <template #default="scope">
                        <el-button type="primary" size="small" @click="handleSelectSchedule(scope.row)">
                          选座购票
                        </el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                  
                  <el-empty v-if="scheduleForm.cinemaId && filteredSchedules.length === 0" description="暂无场次" />
                </div>
                
                <el-alert v-if="movie.isPreSale" type="warning" :closable="false" style="margin-top: 20px;">
                  该电影为预售电影，暂不可购买，敬请期待！
                </el-alert>

                <div class="movie-section">
                  <h3>💬 评论</h3>
                  <div class="comment-form" v-if="userRole === 'user'">
                    <el-input v-model="commentForm.content" type="textarea" placeholder="写下你的评论..." :rows="3" />
                    <div class="comment-rating">
                      <span>评分：</span>
                      <el-rate v-model="commentForm.rating" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
                    </div>
                    <el-button type="primary" @click="submitComment" :loading="commentLoading">发表评论</el-button>
                  </div>
                  <div class="comment-scroll">
                    <div class="comment-list">
                      <div v-for="comment in comments" :key="comment.id" class="comment-item">
                        <div class="comment-header">
                          <el-avatar :size="30" :src="comment.avatar">
                            {{ comment.username ? comment.username.charAt(0).toUpperCase() : 'U' }}
                          </el-avatar>
                          <span class="comment-user">{{ comment.username }}</span>
                          <el-rate :model-value="comment.rating" disabled size="small" />
                        </div>
                        <div class="comment-content">{{ comment.content }}</div>
                        <div class="comment-time">{{ formatDateTime(comment.createTime) }}</div>
                      </div>
                      <el-empty v-if="comments.length === 0" description="暂无评论" />
                    </div>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
        </el-card>
      </el-main>
    </el-container>

    <SeatSelector v-model="seatVisible" :schedule="selectedSchedule" @success="handleBuySuccess" />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSchedules, getCinemaList, getMovieList, getMovieById, getUserInfo, getMovieComments, addComment } from '../api'
import { formatDateTime } from '../utils'
import { useUserStore } from '../stores/user'
import SeatSelector from '../components/SeatSelector.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const username = ref('')
const userAvatar = ref('')
const userRole = ref('')
const loading = ref(false)
const activeTab = ref('movies')

const movie = ref(null)
const movies = ref([])
const cinemas = ref([])
const schedules = ref([])
const comments = ref([])

const selectedSchedule = ref(null)
const seatVisible = ref(false)

const commentLoading = ref(false)
const commentForm = reactive({
  content: '',
  rating: 5
})

const scheduleForm = reactive({
  cinemaId: null
})

const filteredSchedules = computed(() => {
  if (!movie.value || !scheduleForm.cinemaId) return []
  
  const movieId = Number(movie.value.id)
  const cinemaId = Number(scheduleForm.cinemaId)
  
  return schedules.value.filter(s => {
    return Number(s.movieId) === movieId && Number(s.cinemaId) === cinemaId
  })
})

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.success) {
      userAvatar.value = res.avatar || ''
      userRole.value = res.role || ''
      username.value = res.nickname || res.username || ''
    }
  } catch (error) {
    console.error(error)
  }
}

onMounted(async () => {
  loading.value = true
  try {
    await Promise.all([
      loadUserInfo(),
      loadMovie(),
      loadCinemas(),
      loadSchedules()
    ])
    await loadComments()
  } finally {
    loading.value = false
  }
})

const loadComments = async () => {
  try {
    const movieId = route.params.id
    const res = await getMovieComments(movieId, 1, 20)
    if (res.comments) {
      comments.value = res.comments.map(c => ({
        ...c,
        username: c.username || '用户' + c.userId,
        avatar: c.avatar || ''
      }))
    }
  } catch (error) {
    console.error(error)
  }
}

const submitComment = async () => {
  if (!commentForm.content.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commentLoading.value = true
  try {
    const movieId = route.params.id
    const res = await addComment({
      movieId: parseInt(movieId),
      content: commentForm.content,
      rating: commentForm.rating
    })
    if (res.success) {
      ElMessage.success('评论成功')
      commentForm.content = ''
      commentForm.rating = 5
      await loadComments()
    } else {
      ElMessage.error(res.message || '评论失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('评论失败')
  } finally {
    commentLoading.value = false
  }
}

const loadMovie = async () => {
  loading.value = true
  try {
    const movieId = route.params.id
    
    const allMoviesRes = await getMovieList()
    const movieData = await getMovieById(movieId)
    
    if (movieData) {
      movie.value = {
        ...movieData,
        isPreSale: movieData.status === 0
      }
    }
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

const filterSchedules = () => {
  // 触发computed
}

const handleSelectSchedule = (schedule) => {
  selectedSchedule.value = schedule
  seatVisible.value = true
}

const handleBuySuccess = () => {
  seatVisible.value = false
  ElMessage.success('购票成功')
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  background: transparent;
}

.el-header {
  background: linear-gradient(135deg, rgba(15, 12, 41, 0.95) 0%, rgba(48, 43, 99, 0.95) 50%, rgba(36, 36, 62, 0.95) 100%);
  color: #fff;
  line-height: 60px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(20px);
  position: relative;
  z-index: 10;
}

.el-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, #667eea, #764ba2, #667eea);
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
  background: linear-gradient(90deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-size: 200% 200%;
  animation: textGradient 5s ease infinite;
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
  border: 2px solid #667eea;
  box-shadow: 0 0 15px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
}

.user-info .el-avatar:hover {
  transform: scale(1.15);
  box-shadow: 0 0 25px rgba(102, 126, 234, 0.6);
}

.user-info span {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  font-weight: 500;
}

.el-main {
  padding: 30px;
  position: relative;
  z-index: 5;
}

.detail-card {
  border-radius: 28px;
  box-shadow: 0 30px 80px rgba(0, 0, 0, 0.5);
  margin: 0;
  border: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
  animation: fadeInUp 0.8s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(40px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.movie-cover {
  width: 100%;
  max-height: 500px;
  object-fit: cover;
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.movie-title {
  margin: 0 0 25px 0;
  font-size: 42px;
  font-weight: 800;
  color: #fff;
  position: relative;
  padding-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 20px;
  animation: titleGlow 3s ease-in-out infinite;
}

@keyframes titleGlow {
  0%, 100% {
    text-shadow: 0 2px 20px rgba(0, 0, 0, 0.5);
  }
  50% {
    text-shadow: 0 2px 30px rgba(102, 126, 234, 0.6), 0 0 40px rgba(118, 75, 162, 0.4);
  }
}

.movie-title::before {
  content: '🎬';
  font-size: 40px;
  animation: titleIconFloat 2s ease-in-out infinite;
}

@keyframes titleIconFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8px);
  }
}

.movie-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100px;
  height: 5px;
  background: linear-gradient(90deg, #667eea, #764ba2, #667eea);
  border-radius: 3px;
  box-shadow: 0 0 20px rgba(102, 126, 234, 0.6);
}

.movie-tags {
  display: flex;
  gap: 15px;
  margin-bottom: 35px;
}

.movie-tags .el-tag {
  padding: 10px 20px;
  font-size: 15px;
  font-weight: 700;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.movie-tags .el-tag:hover {
  transform: scale(1.05);
}

.movie-section {
  margin-bottom: 40px;
}

.movie-section h3 {
  margin: 0 0 20px 0;
  font-size: 24px;
  font-weight: 800;
  color: var(--color-foreground) !important;
  position: relative;
  padding-left: 25px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.movie-section h3::before {
  content: '';
  display: block;
  width: 6px;
  height: 26px;
  background: linear-gradient(180deg, #667eea, #764ba2);
  border-radius: 3px;
  box-shadow: 0 0 12px rgba(102, 126, 234, 0.5);
}

.movie-section h3::after {
  content: '';
  display: block;
  width: 20px;
  height: 2px;
  background: rgba(255, 255, 255, 0.1);
  margin-left: 10px;
}

.description {
  color: var(--color-foreground);
  line-height: 2.2;
  font-size: 16px;
  background: transparent;
  padding: 25px;
  border-radius: 16px;
  border: none;
  backdrop-filter: none;
  box-shadow: none;
}

.actors {
  color: var(--color-foreground);
  font-size: 16px;
  background: transparent;
  padding: 20px;
  border-radius: 16px;
  border: none;
  backdrop-filter: none;
  box-shadow: none;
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

:deep(.el-table--border::after),
:deep(.el-table--border::before),
:deep(.el-table--group::after),

:deep(.el-alert) {
  background: rgba(243, 156, 18, 0.15);
  border: 1px solid rgba(243, 156, 18, 0.4);
  border-radius: 16px;
}

:deep(.el-alert--warning) {
  background: rgba(243, 156, 18, 0.1);
  border-color: rgba(243, 156, 18, 0.4);
}

:deep(.el-alert--warning .el-alert__title) {
  color: #f39c12;
}

:deep(.el-alert--warning .el-alert__description) {
  color: rgba(255, 255, 255, 0.8);
}

.comment-form {
  margin-bottom: 25px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
}

.comment-rating {
  display: flex;
  align-items: center;
  margin: 15px 0;
}

.comment-rating span {
  margin-right: 15px;
  color: rgba(255, 255, 255, 0.7);
  font-weight: 600;
}

.comment-list {
  margin-top: 25px;
}

.comment-item {
  padding: 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  margin-bottom: 15px;
  background: rgba(255, 255, 255, 0.02);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  animation: commentFadeIn 0.5s ease-out;
}

@keyframes commentFadeIn {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.comment-item:hover {
  background: rgba(255, 255, 255, 0.08);
  transform: translateX(10px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.3);
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 15px;
}

.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 14px;
}

.comment-user {
  font-weight: 700;
  color: #fff;
  font-size: 15px;
}

.comment-content {
  color: rgba(255, 255, 255, 0.85);
  line-height: 1.7;
  margin-bottom: 12px;
}

.comment-time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  font-weight: 500;
}

.comment-scroll {
  max-height: 350px;
  overflow-y: auto;
  border-radius: 16px;
  background: rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 10px;
}

.comment-scroll::-webkit-scrollbar {
  width: 8px;
}

.comment-scroll::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 4px;
}

.comment-scroll::-webkit-scrollbar-thumb {
  background: linear-gradient(180deg, #667eea, #764ba2);
  border-radius: 4px;
  box-shadow: 0 0 10px rgba(102, 126, 234, 0.5);
}

.comment-scroll::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(180deg, #764ba2, #667eea);
}

.comment-scroll::-webkit-scrollbar-track:hover {
  background: rgba(255, 255, 255, 0.08);
}

</style>
