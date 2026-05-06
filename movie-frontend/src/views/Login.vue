<template>
  <div class="login-container">
    <div class="login-bg"></div>

    <!-- Decorative film strip -->
    <div class="film-strip top"></div>
    <div class="film-strip bottom"></div>

    <div class="login-content">
      <div class="logo-section">
        <div class="logo-mark">▶</div>
        <h1 class="title">电影票务</h1>
        <p class="subtitle">CINEMA RESERVATIONS</p>
      </div>

      <el-card class="login-card">
        <el-form :model="loginForm" :rules="rules" ref="loginFormRef">
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="用户名"
              prefix-icon="User"
              size="large"
              clearable
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="密码"
              prefix-icon="Lock"
              size="large"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              class="login-btn"
              @click="handleLogin"
              :loading="loading"
            >
              入 场
            </el-button>
          </el-form-item>
        </el-form>

        <div class="footer">
          <span>还没有账号？</span>
          <el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
        </div>

        <el-divider>演示账号</el-divider>

        <div class="demo-accounts">
          <div class="demo-list">
            <div class="demo-item user" @click="fillAccount('user1', '123456')">
              <span class="demo-role">普通用户</span>
              <span class="demo-cred">user1 / 123456</span>
            </div>
            <div class="demo-item cinema" @click="fillAccount('wanda', '123456')">
              <span class="demo-role">电影院</span>
              <span class="demo-cred">wanda / 123456</span>
            </div>
            <div class="demo-item admin" @click="fillAccount('admin', '123456')">
              <span class="demo-role">管理员</span>
              <span class="demo-cred">admin / 123456</span>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const fillAccount = (username, password) => {
  loginForm.username = username
  loginForm.password = password
}

const handleLogin = async () => {
  await loginFormRef.value.validate()
  loading.value = true

  try {
    const res = await login(loginForm)
    if (res.success) {
      userStore.setToken(res.token)
      userStore.setRole(res.role)
      userStore.setUsername(loginForm.username)
      userStore.setCinemaId(res.cinemaId)
      // api/index.js 拦截器直接从 localStorage 读 token
      localStorage.setItem('token', res.token)
      localStorage.setItem('role', res.role)
      localStorage.setItem('cinemaId', res.cinemaId || '')
      ElMessage.success('登录成功')

      if (res.role === 'admin') {
        router.push('/admin')
      } else if (res.role === 'cinema') {
        router.push('/cinema')
      } else {
        router.push('/user')
      }
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

/* Background — Deep cinema curtain */
.login-bg {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse at 30% 20%, rgba(196, 30, 58, 0.12) 0%, transparent 50%),
    radial-gradient(ellipse at 70% 80%, rgba(212, 165, 116, 0.06) 0%, transparent 50%),
    #141414;
}

.login-bg::after {
  content: '';
  position: absolute;
  inset: 0;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.85' numOctaves='3' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)' opacity='0.04'/%3E%3C/svg%3E");
}

/* Film strip decoration */
.film-strip {
  position: absolute;
  left: 0;
  right: 0;
  height: 24px;
  background: repeating-linear-gradient(
    90deg,
    #1A1A1A 0px,
    #1A1A1A 18px,
    #2A2A2A 18px,
    #2A2A2A 20px
  );
  z-index: 2;
  opacity: 0.6;
}

.film-strip.top { top: 0; border-bottom: 2px solid rgba(196, 30, 58, 0.3); }
.film-strip.bottom { bottom: 0; border-top: 2px solid rgba(196, 30, 58, 0.3); }

.login-content {
  position: relative;
  z-index: 3;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 440px;
  padding: 20px;
  animation: contentReveal 0.8s ease-out;
}

@keyframes contentReveal {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Logo section — Editorial typography */
.logo-section {
  text-align: center;
  margin-bottom: 36px;
  animation: logoReveal 0.8s ease-out 0.1s both;
}

@keyframes logoReveal {
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
}

.logo-mark {
  font-size: 36px;
  color: var(--color-primary);
  margin-bottom: 12px;
  text-shadow: 0 0 30px rgba(196, 30, 58, 0.4);
}

.title {
  font-family: var(--font-display);
  font-size: 42px;
  font-weight: 400;
  color: var(--color-foreground);
  margin: 0 0 8px 0;
  letter-spacing: 0.04em;
  line-height: 1.1;
}

.subtitle {
  font-family: var(--font-display);
  font-size: 13px;
  color: var(--color-accent);
  margin: 0;
  letter-spacing: 0.28em;
  font-weight: 400;
  text-transform: uppercase;
}

/* Card — Ticket stub inspired */
.login-card {
  width: 100%;
  border-radius: var(--radius-sm);
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  animation: cardReveal 0.6s ease-out 0.25s both;
  position: relative;
  overflow: visible;
}

.login-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 3px;
  height: 100%;
  background: var(--gradient-primary);
  border-radius: 3px 0 0 3px;
}

@keyframes cardReveal {
  from { opacity: 0; transform: translateY(40px) scale(0.97); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

.login-card :deep(.el-card__body) {
  padding: 40px 36px 32px;
}

/* Login button */
.login-btn {
  width: 100%;
  height: 48px;
  font-family: var(--font-display);
  font-size: 18px;
  letter-spacing: 0.2em;
  font-weight: 400;
  margin-top: 4px;
}

/* Footer */
.footer {
  text-align: center;
  margin-top: 16px;
  color: var(--color-text-light);
  font-size: 14px;
  font-family: var(--font-body);
}

/* Demo accounts — ticket-stub style */
.demo-accounts {
  margin-top: 8px;
}

.demo-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.demo-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  border-radius: var(--radius-sm);
  border: 1px solid transparent;
  transition: all 0.25s ease;
  font-size: 13px;
  animation: itemReveal 0.4s ease-out both;
}

.demo-item:nth-child(1) { animation-delay: 0.5s; }
.demo-item:nth-child(2) { animation-delay: 0.6s; }
.demo-item:nth-child(3) { animation-delay: 0.7s; }

@keyframes itemReveal {
  from { opacity: 0; transform: translateX(-20px); }
  to { opacity: 1; transform: translateX(0); }
}

.demo-item.user {
  background: rgba(45, 139, 78, 0.08);
  border-color: rgba(45, 139, 78, 0.2);
}
.demo-item.cinema {
  background: rgba(212, 120, 47, 0.08);
  border-color: rgba(212, 120, 47, 0.2);
}
.demo-item.admin {
  background: rgba(196, 30, 58, 0.08);
  border-color: rgba(196, 30, 58, 0.2);
}

.demo-item:hover {
  transform: translateX(6px);
}

.demo-item.user:hover { border-color: rgba(45, 139, 78, 0.5); background: rgba(45, 139, 78, 0.14); }
.demo-item.cinema:hover { border-color: rgba(212, 120, 47, 0.5); background: rgba(212, 120, 47, 0.14); }
.demo-item.admin:hover { border-color: rgba(196, 30, 58, 0.5); background: rgba(196, 30, 58, 0.14); }

.demo-role {
  font-weight: 600;
  color: var(--color-foreground-light);
  font-family: var(--font-body);
}

.demo-cred {
  color: var(--color-text-light);
  font-family: var(--font-mono);
  font-size: 11px;
}

:deep(.el-divider__text) {
  font-size: 12px;
  color: var(--color-text-light);
  letter-spacing: 0.1em;
  background: var(--color-surface);
}

:deep(.el-link) {
  color: var(--color-accent);
}
:deep(.el-link:hover) {
  color: var(--color-accent-light);
}
</style>
