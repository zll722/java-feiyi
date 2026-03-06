<template>
  <div class="inheritor-dashboard" v-loading="loading">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
           <div class="icon-wrap bg-blue"><el-icon><View /></el-icon></div>
           <div class="data-info">
             <div class="label">作品总浏览</div>
             <div class="value">{{ profileData?.viewCount || 0 }}</div>
           </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
           <div class="icon-wrap bg-orange"><el-icon><User /></el-icon></div>
           <div class="data-info">
             <div class="label">粉丝关注数</div>
             <div class="value">{{ profileData?.followerCount || 0 }}</div>
           </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
           <div class="icon-wrap bg-green"><el-icon><Document /></el-icon></div>
           <div class="data-info">
             <div class="label">传承日志数</div>
             <div class="value">0</div>
           </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
           <div class="icon-wrap bg-purple"><el-icon><Star /></el-icon></div>
           <div class="data-info">
             <div class="label">综合热度评分</div>
             <div class="value">0</div>
           </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="welcome-section" v-if="profileData">
      <el-card shadow="never">
        <div class="welcome-content">
          <el-avatar :size="80" :src="profileData.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
          <div class="text">
            <h2>欢迎回来，{{ profileData.realName || profileData.nickname }}大师！</h2>
            <p v-if="profileData.applyStatus === 'APPROVED'">您的档案已通过审核。在工作台，您可以维护非遗作品、撰写传承日志，并与广大非遗爱好者互动。</p>
            <p v-else-if="profileData.applyStatus === 'PENDING'" class="text-warning">您的入驻申请正在审核中，请耐心等待。</p>
            <p v-else class="text-danger">您的入驻申请被驳回，请到【我的档案】检查并重新提交资料。</p>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { View, User, Document, Star } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const profileData = ref<any>(null)

const loadData = async () => {
  loading.value = true
  try {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    if(user.userId) {
       // 注意：此处需要后端支持按当前登录用户查询其传承人档案，现有接口可以尝试调用
       // 如果没有专门的 "获取自己档案" 接口，可能需要新增。
       const res: any = await request.get(`/api/inheritor/profile/me`)
       profileData.value = res
    }
  } catch(e) {} finally { loading.value = false }
}

onMounted(() => loadData())
</script>

<style lang="scss" scoped>
.inheritor-dashboard {
  .data-card {
    display: flex; align-items: center; padding: 10px; border-radius: 8px;
    :deep(.el-card__body) { padding: 10px; display: flex; align-items: center; width: 100%; }
    .icon-wrap { width: 50px; height: 50px; border-radius: 8px; display: flex; justify-content: center; align-items: center; color: #fff; font-size: 24px; margin-right: 15px; }
    .bg-blue { background: #409EFF; }
    .bg-orange { background: #E6A23C; }
    .bg-green { background: #67C23A; }
    .bg-purple { background: #9c27b0; }
    .data-info { .label { font-size: 14px; color: #999; margin-bottom: 5px; } .value { font-size: 24px; font-weight: bold; color: #333; } }
  }

  .welcome-section {
    margin-top: 20px;
    .welcome-content {
      display: flex; align-items: center; gap: 20px;
      .text {
        h2 { margin: 0 0 10px; font-size: 22px; color: #333; }
        p { margin: 0; color: #666; font-size: 14px; }
        .text-warning { color: #E6A23C; }
        .text-danger { color: #F56C6C; }
      }
    }
  }
}
</style>
