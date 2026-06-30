<template>
  <div class="detail-page">
    <div class="detail-content" v-loading="loading">
      <!-- 面包屑 & 返回 -->
      <div class="back-nav">
        <el-button text @click="$router.push('/')">
          <el-icon><ArrowLeft /></el-icon> 返回首页
        </el-button>
        <el-breadcrumb separator=">">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{ post?.categoryName }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <!-- 主体：左边文章 + 右边作者卡 -->
      <div class="detail-body" v-if="post">
        <div class="detail-main">
          <!-- 帖子主体 -->
          <el-card class="post-card" shadow="never">
            <!-- 头图（预留） -->
            <div class="post-cover" v-if="post.cover">
              <img :src="post.cover" alt="封面" />
            </div>

            <!-- 标签 -->
            <div class="post-tags">
              <el-tag size="small" effect="plain" type="primary">{{ post.categoryName }}</el-tag>
              <el-tag v-if="post.isTop" size="small" effect="dark" type="warning">置顶</el-tag>
            </div>

            <!-- 标题 -->
            <h1 class="post-title">{{ post.title }}</h1>

            <!-- 元信息 -->
            <div class="post-meta">
              <div class="meta-left">
                <router-link :to="`/user/${post.userId}`" class="meta-avatar-link">
                  <el-avatar :size="40" class="meta-avatar">{{ post.userName?.charAt(0) }}</el-avatar>
                </router-link>
                <div class="meta-info">
                  <router-link :to="`/user/${post.userId}`" class="meta-author-link">{{ post.userName }}</router-link>
                  <span class="meta-time">{{ post.time }}</span>
                </div>
              </div>
              <div class="meta-stats">
                <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
                <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
              </div>
            </div>

            <el-divider />

            <!-- 正文 -->
            <div class="post-body" v-html="post.content"></div>

            <!-- 底部操作栏 -->
            <el-divider />
            <div class="post-actions">
              <el-button
                :class="['like-btn', { liked: liked }]"
                @click="toggleLike"
                size="large"
              >
                <el-icon><StarFilled v-if="liked" /><Star v-else /></el-icon>
                <span>{{ liked ? '已点赞' : '点赞' }}</span>
                <span class="like-count">{{ post.likeCount }}</span>
              </el-button>
              <el-button size="large" plain @click="scrollToComment" v-if="user">
                <el-icon><Edit /></el-icon> 评论
              </el-button>
              <el-button v-if="canEdit" @click="$router.push(`/post/edit/${post.id}`)" size="large" plain>
                <el-icon><EditPen /></el-icon> 编辑
              </el-button>
            </div>
          </el-card>

          <!-- 评论区 -->
          <el-card class="comment-card" id="comment-section" shadow="never">
            <template #header>
              <div class="comment-header">
                <span class="comment-title">评论</span>
                <el-tag round size="small">{{ post.commentCount || comments.length }} 条</el-tag>
              </div>
            </template>

            <!-- 评论输入 -->
            <div v-if="user" class="comment-writer">
              <el-avatar :size="36" class="writer-avatar">{{ user.name?.charAt(0) }}</el-avatar>
              <div class="writer-body">
                <el-input
                  v-model="commentContent"
                  type="textarea"
                  :rows="3"
                  :placeholder="`${user.name}，说点什么吧...`"
                  resize="none"
                />
                <div class="writer-actions">
                  <el-button type="primary" @click="addComment" :loading="submitting" :disabled="!commentContent.trim()">
                    发表评论
                  </el-button>
                </div>
              </div>
            </div>
            <div v-else class="comment-login-hint">
              <el-icon :size="40"><ChatDotRound /></el-icon>
              <p>登录后参与讨论</p>
              <el-button type="primary" @click="$router.push('/login')" round>去登录</el-button>
            </div>

            <el-divider v-if="comments.length" />

            <!-- 评论树 -->
            <div v-if="commentTree.length" class="comment-list">
              <CommentItem
                v-for="comment in commentTree"
                :key="comment.id"
                :comment="comment"
                :depth="0"
                :post-id="post.id"
                :user="user"
                @delete="deleteComment"
                @replied="loadComments"
              />
            </div>
            <el-empty v-else description="还没有评论，来抢沙发吧~" :image-size="80" />
          </el-card>
        </div>

        <!-- 右侧：作者卡片 -->
        <aside class="detail-side">
          <el-card class="author-card" shadow="never">
            <router-link :to="`/user/${post.userId}`" class="author-top">
              <el-avatar :size="56">{{ post.userName?.charAt(0) }}</el-avatar>
              <span class="author-name">{{ post.userName }}</span>
            </router-link>
            <div class="author-stats">
              <div class="stat-item">
                <span class="stat-num">{{ post.viewCount }}</span>
                <span class="stat-label">阅读</span>
              </div>
              <div class="stat-item">
                <span class="stat-num">{{ post.likeCount }}</span>
                <span class="stat-label">点赞</span>
              </div>
              <div class="stat-item">
                <span class="stat-num">{{ post.commentCount }}</span>
                <span class="stat-label">评论</span>
              </div>
            </div>
            <div class="author-time">
              <el-icon><Clock /></el-icon> 发布于 {{ post.time }}
            </div>
          </el-card>

          <!-- 相关帖子（可由热门帖子填充） -->
        </aside>
      </div>
    </div>

    <!-- 回到顶部 -->
    <el-backtop :right="40" :bottom="60" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, StarFilled, ArrowLeft } from '@element-plus/icons-vue'
import request from '../utils/request'
import CommentItem from '../components/CommentItem.vue'
import '@wangeditor/editor/dist/css/style.css'

const route = useRoute()
const router = useRouter()

const post = ref(null)
const comments = ref([])
const commentContent = ref('')
const liked = ref(false)
const loading = ref(false)
const submitting = ref(false)

const user = computed(() => {
  const u = localStorage.getItem('user')
  return u ? JSON.parse(u) : null
})

const canEdit = computed(() => {
  return user.value && post.value && (user.value.id === post.value.userId || user.value.role === 'ADMIN')
})

/** 平铺评论 → 树形结构 */
const commentTree = computed(() => {
  const list = comments.value
  if (!list || !list.length) return []

  const map = {}
  const roots = []

  // 第一趟：建立 id → 带children的节点映射
  for (const c of list) {
    map[c.id] = { ...c, children: [] }
  }

  // 第二趟：挂到父节点下
  for (const c of list) {
    if (c.parentId && map[c.parentId]) {
      map[c.parentId].children.push(map[c.id])
    } else {
      roots.push(map[c.id])
    }
  }

  return roots
})

async function loadPost() {
  loading.value = true
  try {
    const res = await request.get(`/post/selectById/${route.params.id}`)
    post.value = res.data
    await request.put(`/post/updateView/${route.params.id}`)
    if (user.value) {
      const likeRes = await request.get(`/like/check/${route.params.id}`)
      liked.value = likeRes.data
    }
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

async function loadComments() {
  try {
    const res = await request.get(`/comment/selectByPostId/${route.params.id}`)
    comments.value = res.data
  } catch (e) {
    // handled
  }
}

async function toggleLike() {
  if (!user.value) {
    router.push('/login')
    return
  }
  try {
    const res = await request.post(`/like/toggle/${post.value.id}`)
    liked.value = res.data.liked
    post.value.likeCount += liked.value ? 1 : -1
  } catch (e) {
    // handled
  }
}

async function addComment() {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitting.value = true
  try {
    await request.post('/comment/add', {
      content: commentContent.value,
      postId: post.value.id
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    post.value.commentCount += 1
    await loadComments()
  } catch (e) {
    // handled
  } finally {
    submitting.value = false
  }
}

async function deleteComment(id) {
  try {
    await request.delete(`/comment/delete/${id}`)
    ElMessage.success('删除成功')
    await loadComments()
    // 重新加载帖子以获取准确评论数
    const res = await request.get(`/post/selectById/${route.params.id}`)
    if (res.data) post.value.commentCount = res.data.commentCount
  } catch (e) {
    // handled
  }
}

function scrollToComment() {
  document.getElementById('comment-section')?.scrollIntoView({ behavior: 'smooth' })
}

onMounted(() => {
  loadPost()
  loadComments()
})
</script>

<style scoped>
.detail-page {
  min-height: calc(100vh - 60px);
  background: #f0f2f5;
}

.detail-content {
  max-width: 1100px;
  margin: 0 auto;
  padding: 16px 16px 40px;
}

/* 返回导航 */
.back-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

/* 主体布局 */
.detail-body {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.detail-main {
  flex: 1;
  min-width: 0;
}

/* 帖子卡片 */
.post-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.post-cover img {
  width: 100%;
  max-height: 300px;
  object-fit: cover;
  border-radius: 6px;
  margin-bottom: 16px;
}

.post-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.post-title {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.4;
  color: #1a1a2e;
  margin-bottom: 20px;
}

/* 元信息 */
.post-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.meta-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.meta-avatar {
  flex-shrink: 0;
}

.meta-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.meta-avatar-link {
  flex-shrink: 0;
  transition: opacity 0.2s;
}
.meta-avatar-link:hover {
  opacity: 0.8;
}
.meta-author-link {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  text-decoration: none;
  transition: color 0.2s;
}
.meta-author-link:hover {
  color: #409eff;
}

.meta-time {
  font-size: 12px;
  color: #999;
}

.meta-stats {
  display: flex;
  gap: 20px;
  color: #999;
  font-size: 13px;
}
.meta-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* ==================== 富文本内容样式 ==================== */
.post-body {
  font-size: 16px;
  line-height: 1.9;
  color: #333;
  word-break: break-word;
}

.post-body :deep(h1),
.post-body :deep(h2),
.post-body :deep(h3),
.post-body :deep(h4) {
  margin: 24px 0 12px;
  font-weight: 700;
  color: #1a1a2e;
}

.post-body :deep(h2) {
  font-size: 22px;
  padding-bottom: 8px;
  border-bottom: 2px solid #e8e8e8;
}

.post-body :deep(h3) {
  font-size: 18px;
}

.post-body :deep(p) {
  margin: 12px 0;
}

.post-body :deep(blockquote) {
  margin: 16px 0;
  padding: 14px 20px;
  background: #f7f9fc;
  border-left: 4px solid #667eea;
  border-radius: 0 6px 6px 0;
  color: #555;
  font-size: 15px;
}

.post-body :deep(pre) {
  margin: 16px 0;
  padding: 16px 20px;
  background: #282c34;
  color: #abb2bf;
  border-radius: 8px;
  overflow-x: auto;
  font-size: 14px;
  line-height: 1.6;
}

.post-body :deep(code) {
  background: #f0f0f0;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 0.9em;
  color: #e74c3c;
  font-family: 'Consolas', 'Monaco', monospace;
}

.post-body :deep(pre code) {
  background: transparent;
  color: inherit;
  padding: 0;
}

.post-body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 16px 0;
  font-size: 14px;
}

.post-body :deep(th),
.post-body :deep(td) {
  border: 1px solid #e0e0e0;
  padding: 10px 14px;
  text-align: left;
}

.post-body :deep(th) {
  background: #f5f7fa;
  font-weight: 600;
  color: #333;
}

.post-body :deep(tr:nth-child(even)) {
  background: #fafafa;
}

.post-body :deep(ul),
.post-body :deep(ol) {
  padding-left: 24px;
  margin: 12px 0;
}

.post-body :deep(li) {
  margin: 6px 0;
}

.post-body :deep(img) {
  max-width: 100%;
  border-radius: 6px;
  margin: 12px 0;
}

.post-body :deep(a) {
  color: #667eea;
}

.post-body :deep(strong) {
  font-weight: 700;
  color: #1a1a2e;
}

.post-body :deep(hr) {
  margin: 24px 0;
  border: none;
  border-top: 1px solid #e8e8e8;
}

/* 底部操作栏 */
.post-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.like-btn {
  transition: all 0.3s;
}
.like-btn.liked {
  color: #fff;
  background: #e74c3c;
  border-color: #e74c3c;
}
.like-btn.liked:hover {
  background: #c0392b;
  border-color: #c0392b;
}
.like-count {
  margin-left: 2px;
  font-weight: 600;
}

/* ==================== 评论区 ==================== */
.comment-card {
  border-radius: 8px;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  font-size: 16px;
}

.comment-writer {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}
.writer-avatar {
  flex-shrink: 0;
}
.writer-body {
  flex: 1;
}
.writer-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

.comment-login-hint {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 28px 0;
  color: #999;
}

.comment-list {
  margin-top: 4px;
}

/* 右侧作者卡片 */
.detail-side {
  width: 260px;
  flex-shrink: 0;
  position: sticky;
  top: 76px;
}

.author-card {
  border-radius: 8px;
  text-align: center;
}

.author-top {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  cursor: pointer;
  transition: opacity 0.2s;
}
.author-top:hover {
  opacity: 0.85;
}

.author-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.author-stats {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin: 20px 0;
  padding: 16px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}
.stat-num {
  font-size: 18px;
  font-weight: 700;
  color: #333;
}
.stat-label {
  font-size: 12px;
  color: #999;
}

.author-time {
  font-size: 13px;
  color: #999;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

/* 响应式：窄屏时隐藏侧栏 */
@media (max-width: 900px) {
  .detail-side {
    display: none;
  }
  .post-title {
    font-size: 22px;
  }
}
</style>
