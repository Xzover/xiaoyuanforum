<template>
  <div class="admin-container">
    <div class="admin-content">
      <el-card>
        <el-tabs v-model="activeTab" type="border-card">
          <!-- 数据统计 -->
          <el-tab-pane label="数据统计" name="stats">
            <StatsWidget />
          </el-tab-pane>

          <!-- 用户管理 -->
          <el-tab-pane label="用户管理" name="users">
            <div class="tab-header">
              <el-input v-model="userSearch.name" placeholder="搜索昵称" style="width: 200px" clearable @clear="loadUsers" />
              <el-button type="primary" @click="loadUsers">搜索</el-button>
              <el-button type="success" @click="showUserDialog()">添加用户</el-button>
            </div>
            <el-table :data="users" border stripe v-loading="userLoading">
              <el-table-column prop="id" label="ID" width="60" />
              <el-table-column prop="username" label="用户名" width="120" />
              <el-table-column prop="name" label="昵称" width="120" />
              <el-table-column prop="phone" label="手机号" width="130" />
              <el-table-column prop="email" label="邮箱" width="180" />
              <el-table-column prop="role" label="角色" width="80" />
              <el-table-column label="操作" width="180">
                <template #default="{ row }">
                  <el-button type="primary" size="small" @click="showUserDialog(row)">编辑</el-button>
                  <el-button type="danger" size="small" @click="deleteUser(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 板块管理 -->
          <el-tab-pane label="板块管理" name="categories">
            <div class="tab-header">
              <el-button type="success" @click="showCategoryDialog()">添加板块</el-button>
            </div>
            <el-table :data="categories" border stripe v-loading="catLoading">
              <el-table-column prop="id" label="ID" width="60" />
              <el-table-column prop="name" label="板块名称" width="150" />
              <el-table-column prop="description" label="描述" />
              <el-table-column prop="sortOrder" label="排序" width="80" />
              <el-table-column label="操作" width="180">
                <template #default="{ row }">
                  <el-button type="primary" size="small" @click="showCategoryDialog(row)">编辑</el-button>
                  <el-button type="danger" size="small" @click="deleteCategory(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 帖子管理 -->
          <el-tab-pane label="帖子管理" name="posts">
            <div class="tab-header">
              <el-input v-model="postSearch.title" placeholder="搜索标题" style="width: 200px" clearable @clear="loadPosts" />
              <el-button type="primary" @click="loadPosts">搜索</el-button>
            </div>
            <el-table :data="posts" border stripe v-loading="postLoading">
              <el-table-column prop="id" label="ID" width="60" />
              <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
              <el-table-column prop="userName" label="作者" width="100" />
              <el-table-column prop="categoryName" label="板块" width="100" />
              <el-table-column prop="viewCount" label="浏览" width="70" />
              <el-table-column prop="likeCount" label="点赞" width="70" />
              <el-table-column prop="isTop" label="置顶" width="70">
                <template #default="{ row }">
                  <el-tag :type="row.isTop === 1 ? 'warning' : 'info'" size="small">
                    {{ row.isTop === 1 ? '是' : '否' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="time" label="发布时间" width="160" />
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <el-button type="warning" size="small" @click="toggleTop(row.id)">
                    {{ row.isTop === 1 ? '取消置顶' : '置顶' }}
                  </el-button>
                  <el-button type="danger" size="small" @click="deletePost(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination" v-if="postTotal > 0">
              <el-pagination
                :v-model:current-page="postPageNum"
                :page-size="postPageSize"
                :total="postTotal"
                layout="prev, pager, next"
                @current-change="loadPosts"
              />
            </div>
          </el-tab-pane>

          <!-- 评论管理 -->
          <el-tab-pane label="评论管理" name="comments">
            <div class="tab-header">
              <el-input v-model="commentSearch.content" placeholder="搜索内容" style="width: 200px" clearable @clear="loadComments" />
              <el-input v-model="commentSearch.postId" placeholder="帖子ID" style="width: 120px" clearable @clear="loadComments" />
              <el-input v-model="commentSearch.userId" placeholder="用户ID" style="width: 120px" clearable @clear="loadComments" />
              <el-button type="primary" @click="loadComments">搜索</el-button>
            </div>
            <el-table :data="comments" border stripe v-loading="commentLoading">
              <el-table-column prop="id" label="ID" width="60" />
              <el-table-column prop="content" label="内容" min-width="250" show-overflow-tooltip />
              <el-table-column prop="userName" label="评论者" width="100" />
              <el-table-column prop="postId" label="帖子ID" width="80" />
              <el-table-column label="类型" width="80">
                <template #default="{ row }">
                  <el-tag size="small" :type="row.parentId ? 'warning' : 'info'">
                    {{ row.parentId ? '回复' : '评论' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="time" label="时间" width="160" />
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row }">
                  <el-button type="danger" size="small" @click="deleteComment(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination" v-if="commentTotal > 0">
              <el-pagination
                :v-model:current-page="commentPageNum"
                :page-size="commentPageSize"
                :total="commentTotal"
                layout="prev, pager, next"
                @current-change="loadComments"
              />
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>

    <!-- 用户弹窗 -->
    <el-dialog v-model="userDialogVisible" :title="editingUser.id ? '编辑用户' : '添加用户'" width="450px">
      <el-form :model="editingUser" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="editingUser.username" :disabled="!!editingUser.id" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editingUser.name" />
        </el-form-item>
        <el-form-item label="密码" v-if="!editingUser.id">
          <el-input v-model="editingUser.password" type="password" show-password placeholder="默认123456" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editingUser.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editingUser.email" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUser" :loading="saving">保存</el-button>
      </template>
    </el-dialog>

    <!-- 板块弹窗 -->
    <el-dialog v-model="catDialogVisible" :title="editingCat.id ? '编辑板块' : '添加板块'" width="450px">
      <el-form :model="editingCat" label-width="80px">
        <el-form-item label="板块名称">
          <el-input v-model="editingCat.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editingCat.description" type="textarea" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="editingCat.sortOrder" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="catDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCategory" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import StatsWidget from '../components/StatsWidget.vue'
import request from '../utils/request'

const activeTab = ref('users')

// ============ 用户管理 ============
const users = ref([])
const userLoading = ref(false)
const userSearch = reactive({ name: '' })
const userDialogVisible = ref(false)
const editingUser = reactive({ id: null, username: '', name: '', password: '', phone: '', email: '', role: 'USER' })

function showUserDialog(row) {
  if (row) {
    Object.assign(editingUser, { ...row, password: '' })
  } else {
    Object.assign(editingUser, { id: null, username: '', name: '', password: '', phone: '', email: '', role: 'USER' })
  }
  userDialogVisible.value = true
}

async function loadUsers() {
  userLoading.value = true
  try {
    const res = await request.get('/user/selectAll', { params: userSearch })
    users.value = res.data
  } catch (e) { /* handled */ }
  finally { userLoading.value = false }
}

const saving = ref(false)

async function saveUser() {
  saving.value = true
  try {
    if (editingUser.id) {
      await request.put('/user/update', editingUser)
    } else {
      await request.post('/user/add', editingUser)
    }
    ElMessage.success('保存成功')
    userDialogVisible.value = false
    loadUsers()
  } catch (e) { /* handled */ }
  finally { saving.value = false }
}

async function deleteUser(id) {
  await ElMessageBox.confirm('确定删除该用户吗？', '提示', { type: 'warning' })
  try {
    await request.delete(`/user/delete/${id}`)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (e) { /* handled */ }
}

// ============ 板块管理 ============
const categories = ref([])
const catLoading = ref(false)
const catDialogVisible = ref(false)
const editingCat = reactive({ id: null, name: '', description: '', sortOrder: 0 })

function showCategoryDialog(row) {
  if (row) {
    Object.assign(editingCat, { ...row })
  } else {
    Object.assign(editingCat, { id: null, name: '', description: '', sortOrder: 0 })
  }
  catDialogVisible.value = true
}

async function loadCategories() {
  catLoading.value = true
  try {
    const res = await request.get('/category/selectAll')
    categories.value = res.data
  } catch (e) { /* handled */ }
  finally { catLoading.value = false }
}

async function saveCategory() {
  saving.value = true
  try {
    if (editingCat.id) {
      await request.put('/category/update', editingCat)
    } else {
      await request.post('/category/add', editingCat)
    }
    ElMessage.success('保存成功')
    catDialogVisible.value = false
    loadCategories()
  } catch (e) { /* handled */ }
  finally { saving.value = false }
}

async function deleteCategory(id) {
  await ElMessageBox.confirm('确定删除该板块吗？', '提示', { type: 'warning' })
  try {
    await request.delete(`/category/delete/${id}`)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (e) { /* handled */ }
}

// ============ 帖子管理 ============
const posts = ref([])
const postLoading = ref(false)
const postSearch = reactive({ title: '' })
const postPageNum = ref(1)
const postPageSize = ref(10)
const postTotal = ref(0)

async function loadPosts() {
  postLoading.value = true
  try {
    const res = await request.get('/post/selectPage', {
      params: { ...postSearch, pageNum: postPageNum.value, pageSize: postPageSize.value }
    })
    posts.value = res.data.list
    postTotal.value = res.data.total
  } catch (e) { /* handled */ }
  finally { postLoading.value = false }
}

async function toggleTop(id) {
  try {
    await request.put(`/post/toggleTop/${id}`)
    ElMessage.success('操作成功')
    loadPosts()
  } catch (e) { /* handled */ }
}

async function deletePost(id) {
  await ElMessageBox.confirm('确定删除该帖子吗？', '提示', { type: 'warning' })
  try {
    await request.delete(`/post/delete/${id}`)
    ElMessage.success('删除成功')
    loadPosts()
  } catch (e) { /* handled */ }
}

// ============ 评论管理 ============
const comments = ref([])
const commentLoading = ref(false)
const commentSearch = reactive({ content: '', postId: '', userId: '' })
const commentPageNum = ref(1)
const commentPageSize = ref(10)
const commentTotal = ref(0)

async function loadComments() {
  commentLoading.value = true
  try {
    const res = await request.get('/comment/selectPage', {
      params: { ...commentSearch, pageNum: commentPageNum.value, pageSize: commentPageSize.value }
    })
    comments.value = res.data.list
    commentTotal.value = res.data.total
  } catch (e) { /* handled */ }
  finally { commentLoading.value = false }
}

async function deleteComment(id) {
  await ElMessageBox.confirm('删除该评论将同时删除其所有回复，确定吗？', '警告', { type: 'warning' })
  try {
    await request.delete(`/comment/delete/${id}`)
    ElMessage.success('删除成功')
    loadComments()
  } catch (e) { /* handled */ }
}

onMounted(() => {
  loadUsers()
  loadCategories()
  loadPosts()
  loadComments()
})
</script>

<style scoped>
.admin-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}
.admin-content {
  max-width: 1200px;
  margin: 16px auto;
  padding: 0 16px;
}
.tab-header {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
