<template>
  <div class="profile-container">
    <div class="profile-content" v-if="user">
      <!-- Tab 切换：个人信息 / 我的帖子 / 已点赞 -->
      <el-card>
        <el-tabs v-model="activeTab" @tab-change="onTabChange">
          <!-- ========== 个人信息 ========== -->
          <el-tab-pane label="个人信息" name="info">
            <el-form :model="form" label-width="80px" class="info-form">
              <el-form-item label="头像">
                <div class="avatar-uploader" @click="uploadAvatar" title="点击更换头像">
                  <el-avatar :size="72" :src="form.avatar" />
                  <div class="avatar-mask">
                    <el-icon :size="20"><Camera /></el-icon>
                  </div>
                  <input ref="avatarInput" type="file" accept="image/*" hidden @change="onAvatarChange" />
                </div>
              </el-form-item>
              <el-form-item label="用户名">
                <el-input v-model="form.username" disabled />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="form.name" placeholder="请输入昵称" maxlength="20" show-word-limit />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="form.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="form.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveProfile" :loading="saving">保存修改</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <!-- ========== 我的帖子 ========== -->
          <el-tab-pane label="我的帖子" name="posts">
            <PostCard v-for="post in myPosts" :key="post.id" :post="post" />
            <el-empty v-if="myPosts.length === 0 && !myLoading" description="还没有发布过帖子" />
            <div class="pagination" v-if="myTotal > 0">
              <el-pagination
                :v-model:current-page="myPageNum"
                :page-size="myPageSize"
                :total="myTotal"
                layout="prev, pager, next"
                @current-change="loadMyPosts"
              />
            </div>
          </el-tab-pane>

          <!-- ========== 已点赞 ========== -->
          <el-tab-pane name="liked">
            <template #label>
              <span>已点赞 <el-badge :value="likedTotal" :max="99" v-if="likedTotal > 0" /></span>
            </template>
            <PostCard v-for="post in likedPosts" :key="post.id" :post="post" />
            <el-empty v-if="likedPosts.length === 0 && !likedLoading" description="还没有点赞过帖子" />
            <div class="pagination" v-if="likedTotal > 0">
              <el-pagination
                :v-model:current-page="likedPageNum"
                :page-size="likedPageSize"
                :total="likedTotal"
                layout="prev, pager, next"
                @current-change="loadLikedPosts"
              />
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'
import PostCard from '../components/PostCard.vue'
import request from '../utils/request'

const user = computed(() => {
  const u = localStorage.getItem('user')
  return u ? JSON.parse(u) : null
})

const activeTab = ref('info')
const saving = ref(false)
const myLoading = ref(false)
const likedLoading = ref(false)
const avatarInput = ref(null)

const form = reactive({
  id: null,
  username: '',
  name: '',
  phone: '',
  email: '',
  avatar: '',
  role: ''
})

// --- 我的帖子 ---
const myPosts = ref([])
const myPageNum = ref(1)
const myPageSize = ref(5)
const myTotal = ref(0)

// --- 已点赞 ---
const likedPosts = ref([])
const likedPageNum = ref(1)
const likedPageSize = ref(5)
const likedTotal = ref(0)

// Tab 切换时按需加载
function onTabChange(name) {
  if (name === 'posts' && myPosts.value.length === 0) loadMyPosts()
  if (name === 'liked' && likedPosts.value.length === 0) loadLikedPosts()
}

function initForm() {
  if (user.value) {
    form.id = user.value.id
    form.username = user.value.username || ''
    form.name = user.value.name || ''
    form.phone = user.value.phone || ''
    form.email = user.value.email || ''
    form.avatar = user.value.avatar || ''
    form.role = user.value.role || ''
  }
}

function uploadAvatar() {
  avatarInput.value?.click()
}

async function onAvatarChange(e) {
  const file = e.target.files?.[0]
  if (!file) return
  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await request.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    form.avatar = res.data
    ElMessage.success('头像上传成功')
  } catch (e) {
    ElMessage.error('头像上传失败')
  } finally {
    // 清空 input 以便重复选同一文件
    if (avatarInput.value) avatarInput.value.value = ''
  }
}

async function saveProfile() {
  saving.value = true
  try {
    await request.put(`/${form.role === 'ADMIN' ? 'admin' : 'user'}/update`, {
      id: form.id,
      name: form.name,
      phone: form.phone,
      email: form.email,
      avatar: form.avatar
    })
    const u = { ...user.value, name: form.name, phone: form.phone, email: form.email, avatar: form.avatar }
    localStorage.setItem('user', JSON.stringify(u))
    ElMessage.success('保存成功')
  } catch (e) {
    // handled by interceptor
  } finally {
    saving.value = false
  }
}

// --- 加载我的帖子 ---
async function loadMyPosts() {
  const uid = user.value?.id
  if (!uid) return
  myLoading.value = true
  try {
    const res = await request.get('/post/selectPage', {
      params: { userId: uid, pageNum: myPageNum.value, pageSize: myPageSize.value }
    })
    myPosts.value = res.data?.list || []
    myTotal.value = res.data?.total || 0
  } catch (e) {
    // handled
  } finally {
    myLoading.value = false
  }
}

// --- 加载已点赞帖子 ---
async function loadLikedPosts() {
  likedLoading.value = true
  try {
    const res = await request.get('/post/selectLiked', {
      params: { pageNum: likedPageNum.value, pageSize: likedPageSize.value }
    })
    likedPosts.value = res.data?.list || []
    likedTotal.value = res.data?.total || 0
  } catch (e) {
    // handled
  } finally {
    likedLoading.value = false
  }
}

onMounted(() => {
  initForm()
})
</script>

<style scoped>
.profile-container {
  min-height: calc(100vh - 60px);
  background-color: #f5f5f5;
}

.profile-content {
  max-width: 800px;
  margin: 20px auto;
  padding: 0 16px;
}

.info-form {
  max-width: 480px;
  padding-top: 8px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

.avatar-uploader {
  position: relative;
  cursor: pointer;
  border-radius: 50%;
  overflow: hidden;
  width: 72px;
  height: 72px;
}

.avatar-uploader:hover .avatar-mask {
  opacity: 1;
}

.avatar-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.2s;
}
</style>
