<template>
  <!-- Login/Register 等空白页面，不显示导航和侧边栏 -->
  <div v-if="route.meta.layout === 'blank'">
    <router-view />
  </div>

  <!-- 常规页面：顶部导航 + 侧边栏 + 内容区 -->
  <div v-else class="app-layout">
    <NavBar />
    <div class="app-body">
      <SideBar />
      <main class="app-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { useRoute } from 'vue-router'
import NavBar from './components/NavBar.vue'
import SideBar from './components/SideBar.vue'

const route = useRoute()
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  background-color: #f5f5f5;
}

.app-layout {
  min-height: 100vh;
}

.app-body {
  display: flex;
}

.app-main {
  flex: 1;
  min-width: 0;
  min-height: calc(100vh - 60px);
}
</style>
