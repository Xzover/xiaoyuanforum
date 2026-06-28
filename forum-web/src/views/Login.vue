<template>
  <div class="login-page">
    <!-- 背景装饰圆 -->
    <div class="bg-circle c1"></div>
    <div class="bg-circle c2"></div>
    <div class="bg-circle c3"></div>

    <div class="login-card">
      <!-- 左侧欢迎区 -->
      <div class="card-left">
        <div class="welcome-icon">
          <el-icon :size="48"><School /></el-icon>
        </div>
        <h1>校园论坛</h1>
        <p class="welcome-sub">分享知识，发现精彩</p>
        <div class="feature-list">
          <div class="feature-item">
            <el-icon><ChatDotRound /></el-icon>
            <span>交流学习心得</span>
          </div>
          <div class="feature-item">
            <el-icon><Connection /></el-icon>
            <span>结识校园伙伴</span>
          </div>
          <div class="feature-item">
            <el-icon><TrendCharts /></el-icon>
            <span>分享成长经验</span>
          </div>
        </div>
      </div>

      <!-- 右侧表单区 -->
      <div class="card-right">
        <h2>欢迎回来</h2>
        <p class="form-sub">登录您的账号</p>

        <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名"
              :prefix-icon="User"
              size="large"
              class="custom-input"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              :prefix-icon="Lock"
              show-password
              size="large"
              class="custom-input"
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-form-item prop="role" class="role-item">
            <el-radio-group v-model="form.role" size="default">
              <el-radio-button value="USER">普通用户</el-radio-button>
              <el-radio-button value="ADMIN">管理员</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" class="login-btn" @click="handleLogin" :loading="loading" round>
              登 录
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          还没有账号？<router-link to="/register" class="link">立即注册 →</router-link>
        </div>

        <div class="quick-tips">
          <el-divider><span class="tips-label">快速体验</span></el-divider>
          <div class="tips-row">
            <el-tag type="info" class="tip-tag">👤 user1 / 123456</el-tag>
            <el-tag type="danger" class="tip-tag">🛡️ admin / admin123</el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, School, ChatDotRound, Connection, TrendCharts } from '@element-plus/icons-vue'
import request from '../utils/request'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  role: 'USER'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await request.post('/login', form)
    localStorage.setItem('user', JSON.stringify(res.data))
    ElMessage.success('登录成功')
    if (res.data.role === 'ADMIN') {
      router.push('/admin')
    } else {
      router.push('/')
    }
  } catch (e) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 40%, #0f3460 100%);
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.bg-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.08;
  background: #fff;
}
.bg-circle.c1 {
  width: 500px;
  height: 500px;
  top: -150px;
  right: -100px;
}
.bg-circle.c2 {
  width: 300px;
  height: 300px;
  bottom: -80px;
  left: -80px;
}
.bg-circle.c3 {
  width: 200px;
  height: 200px;
  top: 50%;
  left: 60%;
}

/* 主卡片 */
.login-card {
  display: flex;
  width: 820px;
  min-height: 500px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  z-index: 1;
}

/* 左侧欢迎区 */
.card-left {
  width: 380px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #fff;
}

.welcome-icon {
  width: 88px;
  height: 88px;
  background: rgba(255,255,255,0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
  backdrop-filter: blur(10px);
}

.card-left h1 {
  font-size: 28px;
  margin-bottom: 8px;
  letter-spacing: 2px;
}

.welcome-sub {
  font-size: 14px;
  opacity: 0.85;
  margin-bottom: 32px;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  opacity: 0.9;
}

/* 右侧表单区 */
.card-right {
  flex: 1;
  padding: 48px 44px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.card-right h2 {
  font-size: 24px;
  color: #1a1a2e;
  margin-bottom: 6px;
}

.form-sub {
  color: #999;
  font-size: 14px;
  margin-bottom: 28px;
}

.login-form {
  margin-bottom: 8px;
}

.role-item {
  margin-bottom: 8px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
}

.form-footer {
  text-align: center;
  color: #999;
  font-size: 14px;
  margin-bottom: 20px;
}

.link {
  color: #667eea;
  font-weight: 500;
  text-decoration: none;
}
.link:hover {
  text-decoration: underline;
}

/* 快速体验 */
.quick-tips {
  margin-top: 4px;
}

.tips-label {
  font-size: 12px;
  color: #bbb;
}

.tips-row {
  display: flex;
  justify-content: center;
  gap: 8px;
  flex-wrap: wrap;
}

.tip-tag {
  cursor: pointer;
  font-size: 12px;
}
.tip-tag:hover {
  opacity: 0.8;
}

/* 移动端适配 */
@media (max-width: 860px) {
  .login-card {
    flex-direction: column;
    width: 92%;
    min-height: auto;
  }
  .card-left {
    width: 100%;
    padding: 28px 24px;
  }
  .card-right {
    padding: 28px 24px;
  }
  .feature-list {
    display: none;
  }
}
</style>
