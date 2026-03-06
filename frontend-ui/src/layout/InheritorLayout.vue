<template>
  <div class="inheritor-layout">
    <el-container>
      <el-header class="inheritor-header">
        <div class="logo" @click="router.push('/portal/home')">
          <img src="@/assets/vue.svg" alt="logo" />
          <span class="sys-title">传承人工作台</span>
        </div>
        <div class="user-actions">
          <el-button link type="primary" @click="router.push('/portal/home')">返回门户首页</el-button>
          <el-dropdown>
            <span class="user-info">
              <el-avatar :size="32" :src="userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
              <span class="nickname">{{ userInfo.nickname || userInfo.username }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-container class="main-container">
        <el-aside width="220px" class="inheritor-aside">
          <el-menu
            :default-active="route.path"
            router
            class="side-menu"
          >
            <el-menu-item index="/inheritor/dashboard">
              <el-icon><DataLine /></el-icon>
              <span>数据概览</span>
            </el-menu-item>
            <el-menu-item index="/inheritor/profile">
              <el-icon><Document /></el-icon>
              <span>我的档案</span>
            </el-menu-item>
            <el-menu-item index="/inheritor/media">
              <el-icon><Picture /></el-icon>
              <span>数字资产管理</span>
            </el-menu-item>
            <el-menu-item index="/inheritor/logs">
              <el-icon><EditPen /></el-icon>
              <span>传承日志</span>
            </el-menu-item>
            <el-menu-item index="/inheritor/artworks">
              <el-icon><Brush /></el-icon>
              <span>作品档案簿</span>
            </el-menu-item>
            <el-menu-item index="/inheritor/messages">
              <el-icon><ChatDotRound /></el-icon>
              <span>消息与咨询</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        
        <el-main class="inheritor-main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowDown, SwitchButton, DataLine, Document, Picture, EditPen, Brush, ChatDotRound } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const userInfo = computed(() => {
  const str = localStorage.getItem('user')
  return str ? JSON.parse(str) : {}
})

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/portal/auth')
}
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.inheritor-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.inheritor-header {
  height: 60px; background-color: #2b2b2b; color: #fff; display: flex; align-items: center; justify-content: space-between; padding: 0 30px;
  .logo { 
    display: flex; align-items: center; cursor: pointer;
    img { height: 28px; margin-right: 12px; }
    .sys-title { font-size: 18px; font-weight: bold; letter-spacing: 2px; }
  }
  .user-actions {
    display: flex; align-items: center; gap: 20px;
    .user-info { display: flex; align-items: center; cursor: pointer; color: #fff; margin-left: 10px; .nickname { margin: 0 8px; font-size: 14px; } }
  }
}

.main-container {
  height: calc(100vh - 60px);
}

.inheritor-aside {
  background-color: #fff; border-right: 1px solid #e6e6e6;
  .side-menu { height: 100%; border-right: none; }
}

.inheritor-main-content {
  background-color: #f0f2f5; padding: 20px; box-sizing: border-box; overflow-y: auto;
}
</style>
