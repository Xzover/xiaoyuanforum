<template>
  <div class="create-container">
    <div class="create-content">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>发布帖子</span>
          </div>
        </template>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
          <el-form-item label="帖子标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入标题" maxlength="100" show-word-limit />
          </el-form-item>
          <el-form-item label="所属板块" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择板块" style="width: 200px">
              <el-option
                v-for="cat in categories"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="帖子内容">
            <div style="border: 1px solid #dcdfe6; border-radius: 4px">
              <Toolbar
                :editor="editorRef"
                :defaultConfig="toolbarConfig"
                mode="default"
                style="border-bottom: 1px solid #dcdfe6"
              />
              <Editor
                v-model="form.content"
                :defaultConfig="editorConfig"
                mode="default"
                @onCreated="handleCreated"
                style="height: 400px; overflow-y: hidden"
              />
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">发布</el-button>
            <el-button @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, shallowRef, onBeforeUnmount, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import request from '../utils/request'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])

const form = reactive({
  title: '',
  categoryId: null,
  content: ''
})

const rules = {
  title: [{ required: true, message: '请输入帖子标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择板块', trigger: 'change' }]
}

const editorRef = shallowRef()

const toolbarConfig = {
  excludeKeys: []
}

const editorConfig = {
  placeholder: '请输入帖子内容...',
  MENU_CONF: {
    uploadImage: {
      server: '/api/files/wang/upload',
      fieldName: 'file',
      maxFileSize: 10 * 1024 * 1024
    }
  }
}

function handleCreated(editor) {
  editorRef.value = editor
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (!form.content || form.content === '<p><br></p>') {
    ElMessage.warning('请输入帖子内容')
    return
  }
  submitting.value = true
  try {
    const selectedCat = categories.value.find(c => c.id === form.categoryId)
    await request.post('/post/add', {
      title: form.title,
      content: form.content,
      categoryId: form.categoryId,
      categoryName: selectedCat?.name || ''
    })
    ElMessage.success('发布成功')
    router.push('/')
  } catch (e) {
    // handled
  } finally {
    submitting.value = false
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

onMounted(loadCategories)

onBeforeUnmount(() => {
  if (editorRef.value) {
    editorRef.value.destroy()
  }
})
</script>

<style scoped>
.create-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}
.create-content {
  max-width: 900px;
  margin: 16px auto;
  padding: 0 16px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
