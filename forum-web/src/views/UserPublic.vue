<template>
  <div class="public-profile">
    <div class="public-content" v-loading="userLoading">
      <!-- 用户信息卡片 -->
      <el-card v-if="profile" class="user-card" shadow="never">
        <div class="user-header">
          <el-avatar :size="72" class="user-avatar">{{ profile.name?.charAt(0) }}</el-avatar>
          <div class="user-meta">
            <h2 class="user-name">{{ profile.name }}</h2>
            <span class="user-username">@{{ profile.username }}</span>
            <span class="user-role">
              <el-tag size="small" :type="profile.role === 'ADMIN' ? 'danger' : 'info'">
                {{ profile.role === 'ADMIN' ? '管理员' : '用户' }}
              </el-tag>
            </span>
          </div>
        </div>
        <el-divider />
        <div class="user-stats">
          <div class="stat">
            <span class="stat-num">{{ postTotal }}</span>
            <span class="stat-label">发布的帖子</span>
          </div>
        </div>
      </el-card>

      <!-- 他的帖子 -->
      <el-card class="posts-card" shadow="never">
        <template #header>
          <span class="posts-title">TA 发布的帖子</span>
        </template>
        <PostCard v-for="post in posts" :key="post.id" :post="post" />
        <el-empty v-if="posts.length === 0 && !postLoading" description="TA 还没有发布过帖子" />
        <div class="pagination" v-if="postTotal > 0">
          <el-pagination
            :v-model:current-page="pageNum"
            :page-size="pageSize"
            :total="postTotal"
            layout="prev, pager, next"
            @current-change="loadPosts"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import PostCard from '../components/PostCard.vue'
import request from '../utils/request'

const route = useRoute()

const profile = ref(null)
const posts = ref([])
const userLoading = ref(false)
const postLoading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const postTotal = ref(0)

async function loadProfile() {
  userLoading.value = true
  try {
    const res = await request.get(`/user/selectById/${route.params.id}`)
    profile.value = res.data
  } catch (e) {
    // handled by interceptor
  } finally {
    userLoading.value = false
  }
}

async function loadPosts() {
  postLoading.value = true
  try {
    const res = await request.get('/post/selectPage', {
      params: {
        userId: route.params.id,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    posts.value = res.data?.list || []
    postTotal.value = res.data?.total || 0
  } catch (e) {
    // handled
  } finally {
    postLoading.value = false
  }
}

onMounted(() => {
  loadProfile()
  loadPosts()
})
</script>

<style scoped>
.public-profile {
  min-height: calc(100vh - 60px);
  background: #f5f5f5;
}

.public-content {
  max-width: 800px;
  margin: 20px auto;
  padding: 0 16px;
}

/* 用户卡片 */
.user-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.user-header {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-avatar {
  flex-shrink: 0;
}

.user-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-size: 22px;
  font-weight: 700;
  color: #333;
  margin: 0;
}

.user-username {
  font-size: 13px;
  color: #999;
}

.user-role {
  margin-top: 2px;
}

.user-stats {
  display: flex;
  justify-content: center;
  gap: 40px;
}

.stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-num {
  font-size: 24px;
  font-weight: 700;
  color: #409eff;
}

.stat-label {
  font-size: 13px;
  color: #999;
}

/* 帖子列表 */
.posts-card {
  border-radius: 8px;
}

.posts-title {
  font-weight: 600;
  font-size: 16px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
