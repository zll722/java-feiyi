<template>
  <div class="user-center-overview">
     <div class="user-card">
       <el-avatar :size="80" :src="userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
       <div class="info">
         <h2>{{ userInfo.nickname || userInfo.username }}</h2>
         <p>角色身份：<el-tag size="small" type="info">文化爱好者（普通用户）</el-tag></p>
         <p class="desc">感谢您关注非物质文化遗产，这里记录着您的每一次探索与发现。</p>
       </div>
       <el-button type="primary" plain @click="$router.push('/user/settings')">编辑资料</el-button>
     </div>

     <el-row :gutter="20" class="assets-box">
       <el-col :span="8">
          <div class="asset-item" @click="$router.push('/user/collections')">
             <div class="icon-wrap" style="color: #e6a23c; background: #fdf6ec;"><el-icon><Star /></el-icon></div>
             <div class="text">
               <div class="num">{{ collectionCount }}</div>
               <div class="label">项目收藏</div>
             </div>
          </div>
       </el-col>
       <el-col :span="8">
          <div class="asset-item" @click="$router.push('/user/enrollments')">
             <div class="icon-wrap" style="color: #67c23a; background: #f0f9eb;"><el-icon><Ticket /></el-icon></div>
             <div class="text">
               <div class="num">{{ enrollmentCount }}</div>
               <div class="label">已报名的活动</div>
             </div>
          </div>
       </el-col>
       <el-col :span="8">
          <div class="asset-item" @click="$router.push('/user/clues')">
             <div class="icon-wrap" style="color: #409eff; background: #ecf5ff;"><el-icon><Edit /></el-icon></div>
             <div class="text">
               <div class="num">{{ clueCount }}</div>
               <div class="label">已上报线索</div>
             </div>
          </div>
       </el-col>
     </el-row>
     
     <div class="recent-activities">
       <h3 class="title">常见操作入口</h3>
       <el-empty description="暂无近期动态，快去项目大厅逛逛吧" />
     </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { Star, Ticket, Edit } from '@element-plus/icons-vue'
import { getMyCollections } from '@/api/user/collection'
import { getMyEnrollments } from '@/api/user/enrollment'
import { getMyClues } from '@/api/user/clue'

const userInfo = computed(() => {
  const str = localStorage.getItem('user')
  return str ? JSON.parse(str) : {}
})

const collectionCount = ref(0)
const enrollmentCount = ref(0)
const clueCount = ref(0)

const fetchStats = async () => {
  try {
    const colRes: any = await getMyCollections({ current: 1, size: 1, targetType: 'PROJECT' })
    collectionCount.value = colRes.total || 0

    const enRes: any = await getMyEnrollments()
    enrollmentCount.value = enRes?.length || 0

    const clueRes: any = await getMyClues({ current: 1, size: 1 })
    clueCount.value = clueRes?.total || 0
  } catch (e) {
    console.error('Failed to fetch stats:', e)
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style lang="scss" scoped>
.user-center-overview {
  .user-card {
    display: flex; align-items: center; gap: 20px; padding-bottom: 30px; border-bottom: 1px solid #f0f0f0; margin-bottom: 30px;
    .info {
      flex: 1;
      h2 { margin: 0 0 10px; font-size: 24px; color: #333; }
      p { margin: 0 0 8px; font-size: 14px; color: #666; }
      .desc { color: #999; font-size: 13px; }
    }
  }

  .assets-box {
    margin-bottom: 40px;
    .asset-item {
      display: flex; align-items: center; gap: 15px; padding: 20px; border-radius: 8px; border: 1px solid #ebeef5; cursor: pointer; transition: all 0.3s;
      &:hover { border-color: #dcdfe6; box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05); }
      .icon-wrap { width: 48px; height: 48px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 24px; }
      .text {
        .num { font-size: 24px; font-weight: bold; color: #333; line-height: 1; margin-bottom: 4px; }
        .label { font-size: 13px; color: #999; }
      }
    }
  }

  .recent-activities {
    .title { font-size: 18px; color: #333; margin-bottom: 20px; border-left: 4px solid #409eff; padding-left: 10px; }
  }
}
</style>
