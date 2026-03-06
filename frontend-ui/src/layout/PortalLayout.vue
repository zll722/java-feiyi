<template>
  <div class="portal-layout">
    <!-- 顶部导航栏 -->
    <header class="portal-header">
      <div class="header-content">
        <div class="logo" @click="goHome">
          <img src="@/assets/vue.svg" alt="logo" />
          <span class="sys-title">齐鲁非遗馆</span>
        </div>
        <nav class="nav-menu">
          <el-menu mode="horizontal" :default-active="activeIndex" router :ellipsis="false">
            <el-menu-item index="/portal/home">首页</el-menu-item>
            <el-menu-item index="/portal/projects">非遗项目</el-menu-item>
            <el-menu-item index="/portal/activities">活动体验</el-menu-item>
            <el-menu-item index="/portal/inheritors">传承人名录</el-menu-item>
            <el-menu-item index="/portal/map">文化地图</el-menu-item>
          </el-menu>
        </nav>
        <div class="user-actions">
          <template v-if="isLogin">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" :src="userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                <span class="nickname">{{ userInfo.nickname || userInfo.username }}</span>
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="workbench" v-if="userInfo.role === 'INHERITOR'">
                    <el-icon><Monitor /></el-icon>工作台
                  </el-dropdown-item>
                  <el-dropdown-item command="userCenter" v-else-if="userInfo.role === 'USER'">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="adminDashboard" v-else-if="userInfo.role === 'ADMIN'">
                    <el-icon><Setting /></el-icon>后台管理
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" plain @click="goLogin">登录 / 注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <!-- 中间主内容区 -->
    <main class="portal-main">
      <router-view />
    </main>

    <!-- 底部结构 -->
    <footer class="portal-footer">
      <div class="footer-content">
        <p>山东省非物质文化遗产数字化平台 &copy; 2026</p>
        <p>致力于齐鲁大地非遗文化的保护、传承与弘扬</p>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowDown, Monitor, User, Setting, SwitchButton } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()

const activeIndex = ref(route.path)

watch(() => route.path, (newPath) => {
  // 保持高亮（简单的精准匹配或前缀匹配）
  if (newPath.startsWith('/portal/projects')) activeIndex.value = '/portal/projects'
  else if (newPath.startsWith('/portal/activities')) activeIndex.value = '/portal/activities'
  else if (newPath.startsWith('/portal/inheritors')) activeIndex.value = '/portal/inheritors'
  else activeIndex.value = newPath
})

const isLogin = computed(() => !!localStorage.getItem('token'))
const userInfo = computed(() => {
  const str = localStorage.getItem('user')
  return str ? JSON.parse(str) : {}
})

const goHome = () => router.push('/portal/home')
const goLogin = () => router.push('/portal/auth')

const handleCommand = (command: string) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗?', '提示', { type: 'warning' }).then(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/portal/auth')
    }).catch(() => {})
  } else if (command === 'workbench') {
    router.push('/inheritor/dashboard')
  } else if (command === 'userCenter') {
    router.push('/user/center')
  } else if (command === 'adminDashboard') {
    router.push('/admin/dashboard')
  }
}
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.portal-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f9f9f9;
}

.portal-header {
  background-color: #fff;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
  position: sticky;
  top: 0;
  z-index: 100;

  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: space-between;

    .logo {
      display: flex;
      align-items: center;
      cursor: pointer;
      img { height: 32px; margin-right: 12px; }
      .sys-title { font-size: 20px; font-weight: bold; color: $primary-color; letter-spacing: 2px; }
    }

    .nav-menu {
      flex: 1;
      margin-left: 40px;
      .el-menu {
        border-bottom: none;
        .el-menu-item { font-size: 16px; }
      }
    }

    .user-actions {
      .user-info {
        display: flex;
        align-items: center;
        cursor: pointer;
        padding: 5px 10px;
        &:hover { background: #f5f5f5; border-radius: 4px; }
        .nickname { margin: 0 8px; font-size: 14px; }
      }
    }
  }
}

.portal-main {
  flex: 1;
}

.portal-footer {
  background-color: #2b2b2b;
  color: #999;
  padding: 30px 0;
  text-align: center;
  margin-top: 40px;

  .footer-content {
    max-width: 1200px;
    margin: 0 auto;
    p { margin: 8px 0; font-size: 14px; }
  }
}
</style>
