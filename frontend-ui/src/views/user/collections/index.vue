<template>
  <div class="user-collections">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <span>我的收藏</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="非遗项目" name="PROJECT" />
        <el-tab-pane label="代表性传承人" name="INHERITOR" />
        <el-tab-pane label="传承人作品" name="ARTWORK" />
      </el-tabs>

      <div class="collection-list" v-loading="loading">
        <el-empty v-if="!loading && list.length === 0" description="暂无收藏记录" />
        
        <el-row :gutter="20" v-else>
          <el-col :span="8" v-for="item in list" :key="item.id">
            <el-card class="collection-item" shadow="hover" @click="goToDetail(item)">
              <div class="cover-wrapper">
                <img :src="item.targetCover || 'https://via.placeholder.com/300x200?text=暂无图片'" class="cover" />
                <div class="cancel-btn" @click.stop="handleCancel(item)">
                    <el-icon><StarFilled /></el-icon> 取消收藏
                </div>
              </div>
              <div class="info">
                <div class="title">{{ item.targetName }}</div>
                <div class="desc">{{ item.targetDesc || '暂无简介' }}</div>
                <div class="time">收藏时间: {{ item.createTime }}</div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <div class="pagination-container" v-if="total > 0">
          <el-pagination
            v-model:current-page="queryParams.current"
            v-model:page-size="queryParams.size"
            :total="total"
            layout="prev, pager, next, total"
            @current-change="getList"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { StarFilled } from '@element-plus/icons-vue'
import { getMyCollections, toggleCollection } from '@/api/user/collection'

const router = useRouter()
const activeTab = ref('PROJECT')
const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)

const queryParams = ref({
  current: 1,
  size: 6,
  targetType: 'PROJECT'
})

const getList = async () => {
  loading.value = true
  try {
    const res: any = await getMyCollections(queryParams.value)
    list.value = res.records || []
    total.value = res.total || 0
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const handleTabChange = (name: any) => {
  queryParams.value.targetType = name
  queryParams.value.current = 1
  getList()
}

const goToDetail = (item: any) => {
  if (item.targetType === 'PROJECT') {
    router.push(`/portal/projects/${item.targetId}`)
  } else if (item.targetType === 'INHERITOR') {
    router.push(`/portal/inheritors/${item.targetId}`)
  } else if (item.targetType === 'ARTWORK') {
    ElMessage.info('展示作品大图')
  }
}

const handleCancel = (item: any) => {
  ElMessageBox.confirm('确定要取消收藏吗？', '提示', { type: 'warning' }).then(async () => {
    await toggleCollection(item.targetType, item.targetId)
    ElMessage.success('已取消收藏')
    getList()
  }).catch(() => {})
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.user-collections {
  .header { font-size: 16px; font-weight: bold; }
  .collection-list {
    margin-top: 15px;
    min-height: 300px;
    
    .collection-item {
      margin-bottom: 20px;
      cursor: pointer;
      :deep(.el-card__body) { padding: 0; }
      
      .cover-wrapper {
        position: relative;
        height: 180px;
        .cover { width: 100%; height: 100%; object-fit: cover; }
        .cancel-btn {
          position: absolute; top: 10px; right: 10px; background: rgba(0,0,0,0.6); color: #fff;
          padding: 4px 10px; border-radius: 12px; font-size: 12px; display: flex; align-items: center; gap: 4px;
          opacity: 0; transition: opacity 0.3s;
          &:hover { background: #f56c6c; }
        }
        &:hover .cancel-btn { opacity: 1; }
      }
      .info {
        padding: 15px;
        .title { font-size: 16px; font-weight: bold; margin-bottom: 8px; color: #333; }
        .desc { font-size: 13px; color: #666; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; margin-bottom: 10px; height: 36px; }
        .time { font-size: 12px; color: #999; }
      }
    }
  }
  .pagination-container { display: flex; justify-content: flex-end; margin-top: 20px; }
}
</style>
