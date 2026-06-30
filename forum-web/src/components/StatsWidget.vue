<template>
  <div class="stats-widget" v-loading="loading">
    <!-- 总数概览卡片 -->
    <div class="stats-overview">
      <div class="stat-card users">
        <div class="stat-icon">
          <el-icon :size="28"><User /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-num">{{ stats.totalUsers }}</span>
          <span class="stat-label">注册用户</span>
        </div>
      </div>
      <div class="stat-card posts">
        <div class="stat-icon">
          <el-icon :size="28"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-num">{{ stats.totalPosts }}</span>
          <span class="stat-label">帖子总数</span>
        </div>
      </div>
      <div class="stat-card comments">
        <div class="stat-icon">
          <el-icon :size="28"><ChatDotRound /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-num">{{ stats.totalComments }}</span>
          <span class="stat-label">评论总数</span>
        </div>
      </div>
    </div>

    <!-- 环形图：分类分布 -->
    <el-card shadow="never" class="chart-card" v-if="stats.categoryStats?.length">
      <template #header>
        <span class="chart-title">各板块帖子分布</span>
      </template>
      <div ref="chartRef" class="chart-box"></div>
    </el-card>
    <el-empty v-else description="暂无数据" :image-size="80" />
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'

const stats = ref({})
const loading = ref(false)
const chartRef = ref(null)
let chart = null
let resizeObserver = null

/** 渲染环形图 */
function renderChart() {
  if (!chartRef.value || !stats.value.categoryStats?.length) return

  if (!chart) {
    chart = echarts.init(chartRef.value)
  }

  const data = stats.value.categoryStats.map(c => ({
    name: c.categoryName,
    value: c.postCount
  }))

  chart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} 篇（{d}%）'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { fontSize: 13 }
    },
    series: [{
      type: 'pie',
      radius: ['50%', '75%'],           // 内半径 + 外半径 → 环形图
      center: ['40%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 4,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true,
        position: 'outside',
        formatter: '{b}\n{d}%'
      },
      emphasis: {
        label: { fontSize: 16, fontWeight: 'bold' },
        scaleSize: 8
      },
      data
    }]
  })
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await request.get('/stats/overview')
    stats.value = res.data || {}
    await nextTick()
    renderChart()
    // ResizeObserver 同时兜底窗口缩放和 Tab 切换后的重绘
    if (chartRef.value) {
      resizeObserver = new ResizeObserver(() => chart?.resize())
      resizeObserver.observe(chartRef.value)
    }
  } catch (e) { /* handled by interceptor */ }
  finally { loading.value = false }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  chart?.dispose()
  chart = null
})
</script>

<style scoped>
.stats-widget {
  font-size: 13px;
}

/* ============== 统计卡片 ============== */
.stats-overview {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: transform 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-card.users .stat-icon {
  background: #ecf5ff;
  color: #409eff;
}

.stat-card.posts .stat-icon {
  background: #f0f9eb;
  color: #67c23a;
}

.stat-card.comments .stat-icon {
  background: #fdf6ec;
  color: #e6a23c;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-num {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: #999;
  margin-top: 4px;
}

/* ============== 图表区域 ============== */
.chart-card {
  border-radius: 8px;
}

.chart-title {
  font-weight: 600;
  font-size: 15px;
}

.chart-box {
  width: 100%;
  height: 360px;
}
</style>
