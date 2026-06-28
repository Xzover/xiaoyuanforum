<template>
  <div class="comment-tree-node">
    <div class="comment-row" :class="{ 'is-reply': depth > 0 }">
      <el-avatar :size="depth > 0 ? 32 : 40" class="comment-avatar">
        {{ comment.userName?.charAt(0) }}
      </el-avatar>
      <div class="comment-main">
        <div class="comment-head">
          <span class="comment-name">{{ comment.userName }}</span>
          <span v-if="comment.replyToUserName" class="reply-hint">
            回复 @{{ comment.replyToUserName }}
          </span>
          <span class="comment-time">{{ comment.time }}</span>
        </div>
        <p class="comment-text">{{ comment.content }}</p>
        <div class="comment-foot">
          <el-button text size="small" @click="startReply" v-if="user">
            <el-icon><ChatDotRound /></el-icon> 回复
          </el-button>
          <el-button
            v-if="canDelete"
            type="danger"
            text
            size="small"
            @click="$emit('delete', comment.id)"
          >删除</el-button>
        </div>

        <!-- 内联回复框 -->
        <div v-if="replying" class="reply-box">
          <el-input
            v-model="replyContent"
            type="textarea"
            :rows="2"
            :placeholder="`回复 @${comment.userName}...`"
            resize="none"
          />
          <div class="reply-actions">
            <el-button size="small" @click="cancelReply">取消</el-button>
            <el-button size="small" type="primary" @click="submitReply" :loading="submitting">回复</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 子回复（递归） -->
    <div class="comment-children" v-if="comment.children?.length">
      <CommentItem
        v-for="child in comment.children"
        :key="child.id"
        :comment="child"
        :depth="depth + 1"
        :post-id="postId"
        :user="user"
        @delete="(id) => $emit('delete', id)"
        @replied="$emit('replied')"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const props = defineProps({
  comment: { type: Object, required: true },
  depth: { type: Number, default: 0 },
  postId: { type: Number, required: true },
  user: { type: Object, default: null }
})

const emit = defineEmits(['delete', 'replied'])

const replying = ref(false)
const replyContent = ref('')
const submitting = ref(false)

const canDelete = computed(() => {
  return props.user && (props.user.id === props.comment.userId || props.user.role === 'ADMIN')
})

function startReply() {
  replying.value = true
  replyContent.value = ''
}

function cancelReply() {
  replying.value = false
  replyContent.value = ''
}

async function submitReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  submitting.value = true
  try {
    await request.post('/comment/add', {
      content: replyContent.value,
      postId: props.postId,
      parentId: props.comment.id
    })
    ElMessage.success('回复成功')
    replyContent.value = ''
    replying.value = false
    emit('replied')
  } catch (e) {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.comment-tree-node {
  /* 根节点无边距 */
}

.comment-row {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}

.comment-row.is-reply {
  margin-left: 0;
  border-bottom: 1px dashed #f0f0f0;
}

.comment-avatar {
  flex-shrink: 0;
}

.comment-main {
  flex: 1;
  min-width: 0;
}

.comment-head {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 4px;
}

.comment-name {
  font-weight: 600;
  font-size: 14px;
  color: #333;
}

.reply-hint {
  font-size: 12px;
  color: #909399;
}

.comment-time {
  font-size: 12px;
  color: #bbb;
  margin-left: auto;
}

.comment-text {
  color: #555;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
  margin: 0;
}

.comment-foot {
  display: flex;
  gap: 6px;
  margin-top: 6px;
}

/* 内联回复框 */
.reply-box {
  margin-top: 10px;
  padding: 10px;
  background: #fafafa;
  border-radius: 6px;
}

.reply-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}

/* 子回复缩进区域 */
.comment-children {
  margin-left: 24px;
  padding-left: 12px;
  border-left: 2px solid #e8e8e8;
}
</style>
