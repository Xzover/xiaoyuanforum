<template>
  <div class="post-card" @click="$router.push(`/post/${post.id}`)">
    <div class="post-card-top">
      <span v-if="post.isTop === 1" class="top-tag">置顶</span>
      <span class="category-tag" v-if="post.categoryName">{{ post.categoryName }}</span>
      <span class="post-title">{{ post.title }}</span>
    </div>
    <div class="post-card-meta">
      <span><el-icon><User /></el-icon> {{ post.userName }}</span>
      <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
      <span><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
      <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
      <span class="post-time">{{ post.time }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  post: {
    type: Object,
    required: true
  }
})
</script>

<style scoped>
.post-card {
  background: #fff;
  padding: 16px 20px;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s;
}
.post-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-1px);
}
.post-card-top {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}
.top-tag {
  background: #e6a23c;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  flex-shrink: 0;
}
.category-tag {
  background: #ecf5ff;
  color: #409eff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  flex-shrink: 0;
}
.post-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.post-card-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  color: #999;
  font-size: 13px;
}
.post-card-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}
.post-time {
  margin-left: auto;
}
</style>
