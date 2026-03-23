<template>
  <el-container class="app-wrapper">
    <!-- 左侧菜单 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar-container">
      <div class="logo-area">
        <img src="@/assets/vue.svg" alt="logo" class="logo-img" />
        <transition name="el-fade-in">
          <span v-show="!isCollapse" class="sys-title">聊城非遗馆</span>
        </transition>
      </div>

      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical"
        :collapse="isCollapse"
        background-color="#ffffff"
        text-color="#666666"
        active-text-color="#C83C23"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataBoard /></el-icon>
          <template #title>数据大屏看板</template>
        </el-menu-item>

        <el-menu-item index="/admin/projects">
          <el-icon><Collection /></el-icon>
          <template #title>非遗项目管理</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/activities">
          <el-icon><Calendar /></el-icon>
          <template #title>活动发布与管理</template>
        </el-menu-item>

        <el-menu-item index="/admin/clues">
          <el-icon><MagicStick /></el-icon>
          <template #title>非遗线索审批</template>
        </el-menu-item>

        <el-menu-item index="/admin/inheritors">
          <el-icon><User /></el-icon>
          <template #title>传承人与谱系</template>
        </el-menu-item>

        <el-menu-item index="/admin/media">
          <el-icon><Picture /></el-icon>
          <template #title>非遗数字资产</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/category">
          <el-icon><Operation /></el-icon>
          <template #title>非遗字典配置</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/tags">
          <el-icon><PriceTag /></el-icon>
          <template #title>项目标签配置</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/users">
          <el-icon><Setting /></el-icon>
          <template #title>系统用户管理</template>
        </el-menu-item>

        <el-menu-item index="/admin/announcements">
          <el-icon><ChatLineSquare /></el-icon>
          <template #title>系统公告管理</template>
        </el-menu-item>
        
        <el-menu-item index="/admin/banners">
          <el-icon><PictureRounded /></el-icon>
          <template #title>首页轮播图配置</template>
        </el-menu-item>

        <el-sub-menu index="interaction">
          <template #title>
            <el-icon><ChatDotRound /></el-icon>
            <span>互动与社区反馈</span>
          </template>
          <el-menu-item index="/admin/comments">统一评论管理</el-menu-item>
          <el-menu-item index="/admin/ugc">UGC内容过审</el-menu-item>
          <el-menu-item index="/admin/consultations">在线问答咨询</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container class="main-container">
      <!-- 顶部导航 -->
      <el-header class="navbar">
        <div class="left-action" @click="toggleSidebar">
          <el-icon class="hamburger" :class="{ 'is-active': isCollapse }"><Fold /></el-icon>
          <!-- 这里可选展示面包屑 <el-breadcrumb> -->
        </div>

        <div class="right-menu">
           <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-dropdown-link">
              <el-avatar :size="32" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
              <span class="nickname">{{ userName }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主要内容展示区 -->
      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { DataBoard, Collection, Calendar, Fold, ArrowDown, User, Picture, Operation, Setting, PriceTag, ChatLineSquare, PictureRounded, ChatDotRound, MagicStick } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()

// 侧边栏折叠状态
const isCollapse = ref(false)

// 当前激活的菜单项
const activeMenu = computed(() => {
  return route.path
})

// 用户信息 (暂时从 localStorage 中读取)
const userName = computed(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    return user.nickname || 'Admin'
  }
  return 'Admin'
})

const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

// 顶部下拉菜单处理
const handleCommand = (command: string) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要注销并退出系统吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      // 执行登出 (可以调接口 /api/auth/logout, 这里先直接清缓存)
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/login')
      ElMessage.success('已安全退出')
    }).catch(() => {})
  } else if (command === 'profile') {
    router.push('/admin/profile')
  }
}
</script>

<style lang="scss" scoped>
/* 引用全局变量 */
@import "@/assets/styles/variables.scss";

$sidebar-width: 240px;
$sidebar-bg: #FFFFFF;     // 纯白侧边栏
$navbar-height: 60px;

.app-wrapper {
  height: 100vh;
  width: 100%;
}

/* 侧边栏 */
.sidebar-container {
  background-color: $sidebar-bg;
  transition: width 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.02);
  z-index: 10;
  display: flex;
  flex-direction: column;
  overflow: hidden;

  .logo-area {
    height: $navbar-height;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 16px;
    background-color: $sidebar-bg;
    overflow: hidden;
    white-space: nowrap;
    border-bottom: 1px solid $border-color-light;

    .logo-img {
      width: 32px;
      height: 32px;
      margin-right: 8px;
    }
    .sys-title {
      font-size: 18px;
      font-weight: 600;
      color: $primary-color; /* 使用朱砂红作为 LOGO 字体色 */
      font-family: "Noto Serif SC", serif;
    }
  }

  .el-menu-vertical {
    border-right: none;
    flex: 1;
    overflow-y: auto;
    
    // 隐藏默认滚动条但保留滚动
    &::-webkit-scrollbar {
      display: none;
    }
  }
}

/* 顶部导航与主体 */
.main-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: $bg-color; // 宣纸白背景
}

.navbar {
  height: $navbar-height;
  background-color: rgba(255, 255, 255, 0.85); // 亚克力或半透明纯白效果
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  border-bottom: 1px solid $border-color-light;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.02);
  z-index: 9;

  .left-action {
    display: flex;
    align-items: center;
    
    .hamburger {
      font-size: 20px;
      cursor: pointer;
      color: $text-regular;
      transition: all .3s;
      
      &.is-active {
        transform: rotate(180deg);
      }
      &:hover {
        color: $primary-color;
      }
    }
  }

  .right-menu {
    .user-dropdown-link {
      cursor: pointer;
      display: flex;
      align-items: center;
      padding: 0 8px;
      
      .nickname {
        margin-left: 8px;
        font-size: 14px;
        color: $text-primary;
        font-weight: 500;
      }
    }
  }
}

.app-main {
  /* $navbar-height = 60px */
  height: calc(100vh - 60px);
  width: 100%;
  position: relative;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 24px;
  box-sizing: border-box;
}

/* 页面切换过渡动画 */
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all .4s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-16px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(16px);
}
</style>
