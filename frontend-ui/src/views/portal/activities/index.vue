<template>
  <div class="activities-container">
    <div class="header-section">
      <div class="title-wrap">
        <h2>非遗活动体验</h2>
        <p>近距离感受非遗魅力，参与互动体验</p>
      </div>
    </div>

    <div class="content-section" v-loading="loading">
      <el-empty v-if="activityList.length === 0" description="近期暂无活动" />
      <el-row :gutter="30" v-else>
        <el-col :span="8" v-for="item in activityList" :key="item.id" class="activity-col">
          <el-card class="activity-card" shadow="hover" @click="goDetail(item.id)">
            <div class="cover-wrapper">
              <el-image 
                :src="item.coverImage || 'https://cube.elemecdn.com/9/c2/f0ee8a3c7c9638a54940382568c9dpng.png'" 
                fit="cover" 
                class="cover-img"
              />
              <div class="status-badge" :class="item.status.toLowerCase()">
                {{ getStatusText(item.status) }}
              </div>
            </div>
            <div class="info-wrapper">
              <h3 class="title text-ellipsis" :title="item.title">{{ item.title }}</h3>
              <div class="time"><el-icon><Calendar /></el-icon> {{ formatTime(item.startTime) }}</div>
              <div class="location"><el-icon><Location /></el-icon> {{ item.location }}</div>
              
              <div class="footer-bar">
                <span class="type-tag">{{ getTypeText(item.type) }}</span>
                <span class="enrollment">
                  <el-icon><User /></el-icon> 
                  {{ item.currentEnrollment }}/{{ item.maxCapacity || '不限' }}
                </span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :total="total"
          layout="total, prev, pager, next"
          background
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Calendar, Location, User } from '@element-plus/icons-vue'
import request from '@/utils/request'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const activityList = ref<any[]>([])
const total = ref(0)
const queryParams = ref({ current: 1, size: 9 })

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/api/portal/activities', { params: queryParams.value })
    activityList.value = res.records || []
    total.value = res.total || 0
  } catch(e) {} finally { loading.value = false }
}

const goDetail = (id: number) => router.push(`/portal/activities/${id}`)
const formatTime = (time: string) => dayjs(time).format('YYYY-MM-DD HH:mm')
const getTypeText = (type: string) => {
  const map: Record<string,string> = { EXHIBITION:'展览', WORKSHOP:'工坊体验', TRAINING:'培训课程', OTHER:'其他' }
  return map[type] || '活动'
}
const getStatusText = (status: string) => {
  const map: Record<string,string> = { DRAFT:'草稿', PUBLISHED:'报名中', IN_PROGRESS:'进行中', FINISHED:'已结束', CANCELLED:'已取消' }
  return map[status] || status
}

onMounted(() => loadData())
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.activities-container {
  max-width: 1200px; margin: 0 auto; padding: 40px 20px;
}

.header-section {
  text-align: center; margin-bottom: 50px;
  .title-wrap {
    h2 { font-size: 36px; color: #333; margin: 0 0 10px; font-family: "Noto Serif SC", serif; }
    p { font-size: 16px; color: #666; margin: 0; letter-spacing: 2px; }
  }
}

.activity-col { margin-bottom: 30px; }

.activity-card {
  border-radius: 12px; cursor: pointer; transition: transform 0.3s, box-shadow 0.3s;
  &:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.1); }
  :deep(.el-card__body) { padding: 0; }

  .cover-wrapper {
    height: 200px; position: relative; overflow: hidden;
    .cover-img { width: 100%; height: 100%; transition: transform 0.5s; }
    &:hover .cover-img { transform: scale(1.05); }
    
    .status-badge {
      position: absolute; top: 12px; right: 12px; padding: 4px 12px; border-radius: 4px; font-size: 12px; font-weight: bold; color:#fff;
      &.published { background: #67c23a; }
      &.in_progress { background: #e6a23c; }
      &.finished { background: #909399; }
      &.cancelled { background: #f56c6c; }
    }
  }

  .info-wrapper {
    padding: 20px;
    .title { font-size: 18px; margin: 0 0 12px; color: #333; }
    .time, .location { font-size: 13px; color: #666; margin-bottom: 8px; display: flex; align-items: center; gap: 6px; }
    
    .footer-bar {
      margin-top: 15px; padding-top: 15px; border-top: 1px solid #f0f0f0; display: flex; justify-content: space-between; align-items: center;
      .type-tag { font-size: 12px; color: $primary-color; background: rgba(192, 57, 43, 0.1); padding: 4px 8px; border-radius: 4px; }
      .enrollment { font-size: 13px; color: #999; display: flex; align-items: center; gap: 4px; }
    }
  }
}

.text-ellipsis { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.pagination-wrapper { margin-top: 40px; display: flex; justify-content: center; }
</style>
