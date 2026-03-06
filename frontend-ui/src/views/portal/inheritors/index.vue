<template>
  <div class="inheritors-container">
    <div class="header-section">
      <div class="title-wrap">
        <h2>齐鲁非遗传承人名录</h2>
        <p>百工造物，薪火相传</p>
      </div>
      <div class="search-box">
        <el-input 
          v-model="queryParams.realName" 
          placeholder="搜索传承人姓名..." 
          size="large"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>
    </div>

    <div class="content-section" v-loading="loading">
      <el-empty v-if="inheritorList.length === 0" description="未找到符合条件的传承人" />
      <el-row :gutter="30" v-else>
        <el-col :span="6" v-for="item in inheritorList" :key="item.id" class="inheritor-col">
          <el-card class="inheritor-card" shadow="hover" @click="goDetail(item.id)">
            <div class="avatar-wrapper">
              <el-avatar 
                :size="100" 
                :src="item.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" 
                class="avatar"
              />
              <div class="level-badge" :class="item.level?.toLowerCase()">
                {{ getLevelText(item.level) }}
              </div>
            </div>
            <div class="info-wrapper">
              <h3 class="name">{{ item.realName }}</h3>
              <p class="specialty" :title="item.specialty">技艺专长：{{ item.specialty || '暂无' }}</p>
              
              <div class="projects">
                <el-tag 
                  v-for="p in (item.projects || []).slice(0,2)" 
                  :key="p.projectId" 
                  size="small" 
                  type="info" 
                  effect="light"
                  class="project-tag"
                >
                  {{ p.projectName }}
                </el-tag>
                <span v-if="(item.projects || []).length > 2" class="more-text">等</span>
              </div>

              <div class="meta-data">
                <span><el-icon><View /></el-icon> {{ item.viewCount || 0 }}</span>
                <span><el-icon><User /></el-icon> {{ item.followerCount || 0 }}</span>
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
import { Search, View, User } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const inheritorList = ref<any[]>([])
const total = ref(0)
const queryParams = ref({
  current: 1,
  size: 12,
  realName: '',
  level: ''
})

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/api/portal/inheritors', { params: queryParams.value })
    inheritorList.value = res.records || []
    total.value = res.total || 0
  } catch(e) {} finally { loading.value = false }
}

const handleSearch = () => {
  queryParams.value.current = 1
  loadData()
}

const goDetail = (id: number) => router.push(`/portal/inheritors/${id}`)

const getLevelText = (code: string) => {
  const map: Record<string, string> = { NATIONAL: '国家级', PROVINCIAL: '省级', MUNICIPAL: '市级', COUNTY: '县级' }
  return map[code] || '未知级别'
}

onMounted(() => loadData())
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.inheritors-container {
  max-width: 1200px; margin: 0 auto; padding: 40px 20px;
}

.header-section {
  text-align: center; margin-bottom: 50px;
  .title-wrap {
    h2 { font-size: 36px; color: #333; margin: 0 0 10px; font-family: "Noto Serif SC", serif; }
    p { font-size: 16px; color: #666; margin: 0 0 30px; letter-spacing: 4px; }
  }
  .search-box { width: 500px; margin: 0 auto; }
}

.inheritor-col { margin-bottom: 30px; }

.inheritor-card {
  border-radius: 12px; cursor: pointer; text-align: center; transition: all 0.3s;
  &:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.1); }
  
  .avatar-wrapper {
    position: relative; margin: 20px auto 15px; width: 100px;
    .avatar { border: 3px solid #f0f0f0; box-shadow: 0 4px 10px rgba(0,0,0,0.1); }
    .level-badge {
      position: absolute; bottom: 0; left: 50%; transform: translateX(-50%);
      padding: 2px 8px; border-radius: 10px; font-size: 12px; color: #fff; white-space: nowrap; box-shadow: 0 2px 4px rgba(0,0,0,0.1);
      &.national { background: #c0392b; }
      &.provincial { background: #d35400; }
      &.municipal { background: #27ae60; }
      &.county { background: #2980b9; }
    }
  }

  .info-wrapper {
    padding: 0 15px 20px;
    .name { font-size: 18px; margin: 0 0 8px; color: #333; }
    .specialty { font-size: 13px; color: #666; margin: 0 0 15px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    
    .projects {
      min-height: 24px; margin-bottom: 15px;
      .project-tag { margin-right: 4px; margin-bottom: 4px; }
      .more-text { font-size: 12px; color: #999; }
    }

    .meta-data {
      border-top: 1px dashed #eee; padding-top: 15px; display: flex; justify-content: center; gap: 30px; font-size: 13px; color: #999;
      span { display: flex; align-items: center; gap: 4px; }
    }
  }
}

.pagination-wrapper { margin-top: 40px; display: flex; justify-content: center; }
</style>
