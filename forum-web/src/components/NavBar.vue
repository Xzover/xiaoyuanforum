<template>
  <el-header class="navbar">
    <div class="navbar-left">
      <router-link to="/" class="logo">
        <el-icon size="24"><School /></el-icon>
        <span>校园论坛</span>
      </router-link>
      <el-menu
        mode="horizontal"
        :default-active="activeIndex"
        router
        class="navbar-menu"
      >
        <el-menu-item index="/">首页</el-menu-item>
      </el-menu>
    </div>
    <div class="navbar-center">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索帖子..."
        :prefix-icon="Search"
        class="search-input"
        @keyup.enter="doSearch"
        clearable
      />
    </div>
    <div class="navbar-right">
      <template v-if="user">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="32" :src="user.avatar" />
            <span class="username">{{ user.name }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon> 个人中心
              </el-dropdown-item>
              <el-dropdown-item command="changePassword">
                <el-icon><Lock /></el-icon> 修改密码
              </el-dropdown-item>
              <el-dropdown-item v-if="user.role === 'ADMIN'" command="admin">
                <el-icon><Setting /></el-icon> 管理后台
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon><SwitchButton /></el-icon> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>
      <template v-else>
        <el-button type="primary" @click="$router.push('/login')">登录</el-button>
        <el-button @click="$router.push('/register')">注册</el-button>
      </template>
    </div>
    <ChangePasswordDialog v-model="showPwdDialog" />
  </el-header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Search, Lock } from '@element-plus/icons-vue'
import ChangePasswordDialog from './ChangePasswordDialog.vue'

const router = useRouter()
const route = useRoute()
const searchKeyword = ref('')
const showPwdDialog = ref(false)

const user = computed(() => {
  const u = localStorage.getItem('user')
  return u ? JSON.parse(u) : null
})

const activeIndex = computed(() => route.path)

function doSearch() {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/', query: { search: searchKeyword.value.trim() } })
  }
}

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/user/profile')
  } else if (command === 'changePassword') {
    showPwdDialog.value = true
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    localStorage.removeItem('user')
    window.location.href = '/login'
  }
}

onMounted(() => {
  if (route.query.search) {
    searchKeyword.value = route.query.search
  }
})
</script>

<style scoped>
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  padding: 0 24px;
  height: 60px;
  position: sticky;
  top: 0;
  z-index: 100;
}
.navbar-left {
  display: flex;
  align-items: center;
  gap: 20px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
  text-decoration: none;
}
.navbar-menu {
  border-bottom: none !important;
}
.navbar-center {
  flex: 1;
  display: flex;
  justify-content: center;
  max-width: 400px;
  margin: 0 auto;
}
.navbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.search-input {
  width: 100%;
  max-width: 360px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.username {
  font-size: 14px;
  color: #333;
}
</style>
