<template>
  <div class="user-layout">
    <!-- 顶部直接复用 Portal 的公用样式思维，或者极简化 -->
    <el-header class="user-header">
      <div class="logo" @click="router.push('/portal/home')">
        <img src="@/assets/vue.svg" alt="logo" />
        <span class="sys-title">个人中心</span>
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

    <div class="main-body">
      <div class="nav-sidebar">
        <el-menu :default-active="route.path" router class="side-menu">
           <el-menu-item index="/user/center">
             <el-icon><User /></el-icon>
             <span>我的概览</span>
           </el-menu-item>
           <el-menu-item index="/user/collections">
             <el-icon><Star /></el-icon>
             <span>我的收藏</span>
           </el-menu-item>
           <el-menu-item index="/user/enrollments">
             <el-icon><Ticket /></el-icon>
             <span>活动报名记录</span>
           </el-menu-item>
           <el-menu-item index="/user/consultations">
              <el-icon><ChatDotRound /></el-icon>
              <span>我的咨询</span>
           </el-menu-item>
           <el-menu-item index="/user/clues">
             <el-icon><Edit /></el-icon>
             <span>我的上报线索</span>
           </el-menu-item>
           <el-menu-item index="/user/settings">
             <el-icon><Setting /></el-icon>
             <span>账号设置</span>
           </el-menu-item>
        </el-menu>
      </div>
      
      <div class="content-area">
         <router-view />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowDown, SwitchButton, User, Star, Ticket, Edit, Setting, ChatDotRound } from '@element-plus/icons-vue'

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

.user-layout {
  min-height: 100vh; background-color: #f5f7fa; display: flex; flex-direction: column;
}

.user-header {
  height: 60px; background-color: #fff; box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05); display: flex; align-items: center; justify-content: space-between; padding: 0 40px;
  .logo { 
    display: flex; align-items: center; cursor: pointer;
    img { height: 28px; margin-right: 12px; }
    .sys-title { font-size: 18px; font-weight: bold; color: $primary-color; letter-spacing: 2px; }
  }
  .user-actions {
    display: flex; align-items: center; gap: 20px;
    .user-info { display: flex; align-items: center; cursor: pointer; margin-left: 10px; .nickname { margin: 0 8px; font-size: 14px; } }
  }
}

.main-body {
  flex: 1; max-width: 1200px; width: 100%; margin: 30px auto; display: flex; gap: 20px;
}

.nav-sidebar {
  width: 220px; background: #fff; border-radius: 8px; padding: 10px 0; box-shadow: 0 2px 12px 0 rgba(0,0,0,0.02);
  .side-menu { border-right: none; }
}

.content-area {
  flex: 1; background: #fff; border-radius: 8px; padding: 30px; box-shadow: 0 2px 12px 0 rgba(0,0,0,0.02); min-height: 500px;
}
</style>
