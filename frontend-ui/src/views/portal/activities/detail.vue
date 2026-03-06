<template>
  <div class="activity-detail-container" v-loading="loading">
    <div class="content-wrapper" v-if="activityData">
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/portal/activities' }">活动大厅</el-breadcrumb-item>
        <el-breadcrumb-item>活动详情</el-breadcrumb-item>
      </el-breadcrumb>

      <el-card class="main-card" shadow="never">
        <el-row :gutter="40">
          <el-col :span="10">
            <el-image 
              :src="activityData.coverImage || 'https://cube.elemecdn.com/9/c2/f0ee8a3c7c9638a54940382568c9dpng.png'" 
              fit="cover" 
              class="cover-image"
            />
          </el-col>
          <el-col :span="14" class="info-col">
            <div class="header">
              <el-tag :type="getStatusType(activityData.status)" effect="dark">{{ getStatusText(activityData.status) }}</el-tag>
              <h1>{{ activityData.title }}</h1>
            </div>
            
            <div class="meta-info">
              <div class="meta-item"><el-icon><Calendar /></el-icon> <span>活动时间：</span>{{ formatTime(activityData.startTime) }} ~ {{ formatTime(activityData.endTime) }}</div>
              <div class="meta-item"><el-icon><Location /></el-icon> <span>活动地点：</span>{{ activityData.location }}</div>
              <div class="meta-item"><el-icon><Menu /></el-icon> <span>活动类型：</span>{{ getTypeText(activityData.type) }}</div>
              <div class="meta-item"><el-icon><User /></el-icon> <span>报名情况：</span>{{ activityData.currentEnrollment }} / {{ activityData.maxCapacity || '不限' }} 人</div>
            </div>

            <div class="action-area">
              <el-button 
                type="primary" 
                size="large" 
                class="enroll-btn" 
                :disabled="activityData.status !== 'PUBLISHED' || isEnrolled"
                @click="handleEnroll"
              >
                {{ isEnrolled ? '已报名' : (activityData.status === 'PUBLISHED' ? '立即报名' : '报名未开始或已结束') }}
              </el-button>
              <el-button size="large" :icon="Share" @click="handleShare">分享</el-button>
            </div>
          </el-col>
        </el-row>
      </el-card>

      <div class="description-section">
        <h3 class="section-title">活动详情</h3>
        <div class="desc-content" v-html="activityData.description || '暂无详细介绍'"></div>
      </div>
    </div>
    
    <el-empty v-else-if="!loading" description="活动不存在或已下架" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Calendar, Location, Menu, User, Share } from '@element-plus/icons-vue'
import request from '@/utils/request'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const activityData = ref<any>(null)
const isEnrolled = ref(false)

const loadDetail = async () => {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const res: any = await request.get(`/api/portal/activities/${id}`)
    activityData.value = res
    await checkEnrollment(id)
  } catch(e) {} finally { loading.value = false }
}

const checkEnrollment = async (activityId: any) => {
  if (localStorage.getItem('token')) {
    try {
      const records: any = await request.get('/api/enrollments/mine')
      if (records && Array.isArray(records)) {
        isEnrolled.value = records.some((item: any) => 
          String(item.activityId) === String(activityId) && item.status !== 'CANCELLED'
        )
      }
    } catch(e) {}
  }
}

const handleEnroll = async () => {
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录后再进行报名')
    router.push({ path: '/portal/auth', query: { redirect: route.fullPath } })
    return
  }

  const userStr = localStorage.getItem('user');
  const user = userStr ? JSON.parse(userStr) : null;
  const phone = user?.phone || '13800138000'; // Fallback if no phone recorded
  const realName = user?.nickname || user?.username || '文化爱好者'; // Get user's name
  
  ElMessageBox.confirm('确定要报名参加该活动吗？', '报名确认', { type: 'info' }).then(async () => {
    try {
      await request.post(`/api/enrollments`, { activityId: activityData.value.id, phone: phone, realName: realName })
      ElMessage.success('报名成功！您可在个人中心查看凭证。')
      isEnrolled.value = true
      loadDetail() // 刷新人数
    } catch(err) {}
  }).catch(() => {})
}

const handleShare = () => {
  if (!activityData.value) return;
  const shareText = `快来看看这个精彩的非遗活动：${activityData.value.title}\n${window.location.href}`;
  if (navigator.clipboard && navigator.clipboard.writeText) {
    navigator.clipboard.writeText(shareText).then(() => {
      ElMessage.success('活动链接已复制到剪贴板，快去分享吧！');
    }).catch(() => {
      ElMessage.error('复制失败，请手动复制浏览器地址栏链接。');
    });
  } else {
    // Fallback if clipboard API is not available
    const textArea = document.createElement("textarea");
    textArea.value = shareText;
    document.body.appendChild(textArea);
    textArea.select();
    try {
      document.execCommand('copy');
      ElMessage.success('活动链接已复制到剪贴板，快去分享吧！');
    } catch (err) {
      ElMessage.error('复制失败，请手动复制浏览器地址栏链接。');
    }
    document.body.removeChild(textArea);
  }
}

const formatTime = (time: string) => dayjs(time).format('YYYY-MM-DD HH:mm')
const getTypeText = (type: string) => ({ EXHIBITION:'展览', WORKSHOP:'工坊体验', TRAINING:'培训课程', OTHER:'其他' }[type] || '活动')
const getStatusText = (status: string) => ({ DRAFT:'草稿', PUBLISHED:'报名中', IN_PROGRESS:'进行中', FINISHED:'已结束', CANCELLED:'已取消' }[status] || status)
const getStatusType = (status: string): any => ({ PUBLISHED:'success', IN_PROGRESS:'warning', CANCELLED:'danger', FINISHED:'info' }[status] || 'info')

onMounted(() => loadDetail())
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.activity-detail-container {
  background: #f9f9f9; min-height: calc(100vh - 64px); padding: 30px 0;
}

.content-wrapper {
  max-width: 1200px; margin: 0 auto;
}

.breadcrumb { margin-bottom: 20px; font-size: 14px; }

.main-card {
  border-radius: 12px; margin-bottom: 30px;
  .cover-image { width: 100%; height: 320px; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }

  .info-col {
    display: flex; flex-direction: column; padding: 20px 0 20px 20px;
    
    .header {
      h1 { font-size: 28px; margin: 15px 0 25px; color: #333; }
    }

    .meta-info {
      flex: 1; display: flex; flex-direction: column; gap: 15px;
      .meta-item {
        display: flex; align-items: center; font-size: 15px; color: #444;
        .el-icon { margin-right: 8px; color: #999; font-size: 18px; }
        span { color: #999; margin-right: 5px; }
      }
    }

    .action-area {
      margin-top: 30px; display: flex; gap: 20px;
      .enroll-btn { width: 180px; font-size: 16px; letter-spacing: 2px; }
    }
  }
}

.description-section {
  background: #fff; padding: 40px; border-radius: 12px;
  .section-title { font-size: 22px; margin: 0 0 20px; padding-bottom: 15px; border-bottom: 1px solid #efefef; color: #333; }
  .desc-content {
    font-size: 16px; line-height: 1.8; color: #555;
    :deep(img) { max-width: 100%; border-radius: 6px; margin: 10px 0; }
  }
}
</style>
