<template>
  <div class="sidebar" :class="{ collapsed: isCollapsed }">
    <!-- 用户信息区 -->
    <div class="sidebar-user" v-if="user">
      <el-avatar :size="isCollapsed ? 36 : 44" :src="user.avatar" />
      <div v-if="!isCollapsed" class="sidebar-user-text">
        <div class="sidebar-user-name">{{ user.name }}</div>
        <el-tag size="small" :type="user.role === 'ADMIN' ? 'danger' : ''">
          {{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}
        </el-tag>
      </div>
    </div>
    <div class="sidebar-user" v-else>
      <el-avatar :size="36" />
      <span v-if="!isCollapsed" class="sidebar-login-hint" @click="$router.push('/login')">点击登录</span>
    </div>

    <!-- 菜单 -->
    <el-menu
      :default-active="activeIndex"
      :collapse="isCollapsed"
      router
      class="sidebar-menu"
    >
      <el-menu-item index="/">
        <el-icon><HomeFilled /></el-icon>
        <span>首页</span>
      </el-menu-item>
      <el-menu-item index="/user/profile" v-if="user">
        <el-icon><User /></el-icon>
        <span>个人中心</span>
      </el-menu-item>
      <el-menu-item index="/post/create" v-if="user">
        <el-icon><Edit /></el-icon>
        <span>发布帖子</span>
      </el-menu-item>
      <el-menu-item v-if="user" @click="showPwdDialog = true">
        <el-icon><Lock /></el-icon>
        <span>修改密码</span>
      </el-menu-item>
      <el-menu-item index="/admin" v-if="user?.role === 'ADMIN'">
        <el-icon><Setting /></el-icon>
        <span>管理后台</span>
      </el-menu-item>
      <el-menu-item v-if="user" @click="handleLogout">
        <el-icon><SwitchButton /></el-icon>
        <span>退出登录</span>
      </el-menu-item>
    </el-menu>

    <!-- 修改密码弹窗 -->
    <ChangePasswordDialog v-model="showPwdDialog" />

    <!-- 收起/展开按钮 -->
    <div class="sidebar-toggle" @click="toggleCollapse">
      <el-icon :size="18"><DArrowLeft v-if="!isCollapsed" /><DArrowRight v-else /></el-icon>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import ChangePasswordDialog from './ChangePasswordDialog.vue'

const showPwdDialog = ref(false)
const route = useRoute()

const user = computed(() => {
  const u = localStorage.getItem('user')
  return u ? JSON.parse(u) : null
})

const activeIndex = computed(() => {
  // 将 /post/123 这类路径映射到首页，避免误高亮
  if (route.path === '/' || route.path.startsWith('/post/')) return '/'
  if (route.path.startsWith('/user/profile')) return '/user/profile'
  if (route.path.startsWith('/post/create')) return '/post/create'
  if (route.path.startsWith('/admin')) return '/admin'
  return '/'
})

// 从 localStorage 读取折叠状态
const isCollapsed = ref(localStorage.getItem('sidebarCollapsed') === 'true')

function toggleCollapse() {
  isCollapsed.value = !isCollapsed.value
  localStorage.setItem('sidebarCollapsed', isCollapsed.value.toString())
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
  } catch {
    return
  }
  localStorage.removeItem('user')
  window.location.href = '/login'
}
</script>

<style scoped>
.sidebar {
  width: 220px;
  min-height: calc(100vh - 60px);
  background: #fff;
  border-right: 1px solid #e8e8e8;
  display: flex;
  flex-direction: column;
  position: sticky;
  top: 60px;
  transition: width 0.25s ease;
  overflow: hidden;
  flex-shrink: 0;
}

.sidebar.collapsed {
  width: 64px;
}

/* 用户信息区 */
.sidebar-user {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 16px;
  border-bottom: 1px solid #f0f0f0;
  min-height: 72px;
}

.sidebar.collapsed .sidebar-user {
  justify-content: center;
  padding: 16px 8px;
}

.sidebar-user-text {
  overflow: hidden;
  white-space: nowrap;
}

.sidebar-user-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 120px;
}

.sidebar-login-hint {
  color: #409eff;
  cursor: pointer;
  font-size: 13px;
}

/* 菜单 */
.sidebar-menu {
  flex: 1;
  border-right: none !important;
  overflow-y: auto;
  padding: 8px 0;
}

.sidebar-menu .el-menu-item {
  height: 44px;
  line-height: 44px;
  font-size: 14px;
}

/* 收起/展开 */
.sidebar-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 40px;
  border-top: 1px solid #f0f0f0;
  cursor: pointer;
  color: #999;
  transition: background 0.2s;
}

.sidebar-toggle:hover {
  background: #f5f5f5;
  color: #333;
}
</style>
