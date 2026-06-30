<template>
  <div class="home-container">
    <div class="home-content">
      <!-- 左侧板块列表 -->
      <aside class="sidebar">
        <el-card>
          <template #header>
            <span class="sidebar-title">帖子板块</span>
          </template>
          <el-menu :default-active="activeCategory" @select="handleCategorySelect">
            <el-menu-item index="">
              <el-icon><Grid /></el-icon>
              <span>全部帖子</span>
            </el-menu-item>
            <el-menu-item v-for="cat in categories" :key="cat.id" :index="String(cat.id)">
              <el-icon><Folder /></el-icon>
              <span>{{ cat.name }}</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </aside>

      <!-- 中间帖子列表 -->
      <main class="main-content">
        <div class="main-header">
          <el-button type="primary" @click="goCreate" v-if="user">
            <el-icon><Edit /></el-icon> 发布帖子
          </el-button>
          <el-button type="primary" @click="$router.push('/login')" v-else>
            登录后发帖
          </el-button>
        </div>
        <PostCard v-for="post in posts" :key="post.id" :post="post" />
        <div v-if="posts.length === 0 && !loading" class="empty-tip">暂无帖子</div>
        <div class="pagination" v-if="total > 0">
          <el-pagination
            :v-model:current-page="pageNum"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="loadPosts"
          />
        </div>
      </main>

      <!-- 右侧：热门排行 -->
      <aside class="hot-sidebar">
        <el-card>
          <template #header>
            <span class="sidebar-title">热门排行</span>
          </template>
          <div class="hot-item" v-for="(item, index) in hotPosts" :key="item.id" @click="$router.push(`/post/${item.id}`)">
            <span class="hot-rank" :class="{ 'top3': index < 3 }">{{ index + 1 }}</span>
            <span class="hot-title">{{ item.title }}</span>
            <span class="hot-views">{{ item.viewCount }}阅读</span>
          </div>
          <div v-if="hotPosts.length === 0" class="empty-tip">暂无数据</div>
        </el-card>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import PostCard from '../components/PostCard.vue'

import request from '../utils/request'

const router = useRouter()
const route = useRoute()

const user = computed(() => {
  const u = localStorage.getItem('user')
  return u ? JSON.parse(u) : null
})

const categories = ref([])
const posts = ref([])
const hotPosts = ref([])
const activeCategory = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

function goCreate() {
  if (user.value) {
    router.push('/post/create')
  } else {
    router.push('/login')
  }
}

function handleCategorySelect(index) {
  activeCategory.value = index
  pageNum.value = 1
  loadPosts()
}

async function loadPosts() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: 'APPROVED'
    }
    if (activeCategory.value) {
      params.categoryId = parseInt(activeCategory.value)
    }
    if (route.query.search) {
      params.title = route.query.search
    }
    const res = await request.get('/post/selectPage', { params })
    posts.value = res.data.list
    total.value = res.data.total
  } catch (e) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    const res = await request.get('/category/selectAll')
    categories.value = res.data
  } catch (e) {
    // handled
  }
}

async function loadHotPosts() {
  try {
    const res = await request.get('/post/selectHot')
    hotPosts.value = res.data
  } catch (e) {
    // handled
  }
}

onMounted(() => {
  loadCategories()
  loadHotPosts()
  loadPosts()
})

watch(() => route.query.search, () => {
  pageNum.value = 1
  loadPosts()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}
.home-content {
  display: flex;
  gap: 16px;
  max-width: 1200px;
  margin: 16px auto;
  padding: 0 16px;
}
.sidebar {
  width: 200px;
  flex-shrink: 0;
}
.sidebar-title {
  font-weight: 600;
  font-size: 16px;
}
.main-content {
  flex: 1;
  min-width: 0;
}
.main-header {
  margin-bottom: 12px;
}
.hot-sidebar {
  width: 260px;
  flex-shrink: 0;
}
.hot-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  font-size: 13px;
}
.hot-item:hover {
  color: #409eff;
}
.hot-rank {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  background: #eee;
  font-size: 12px;
  font-weight: bold;
  flex-shrink: 0;
}
.hot-rank.top3 {
  background: #e6a23c;
  color: #fff;
}
.hot-title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.hot-views {
  color: #999;
  font-size: 11px;
  flex-shrink: 0;
}
.empty-tip {
  text-align: center;
  color: #999;
  padding: 40px 0;
}
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
