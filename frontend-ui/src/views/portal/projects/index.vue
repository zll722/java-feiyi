<template>
  <div class="projects-container">
    <!-- 头部搜索与过滤区 -->
    <div class="filter-section">
      <div class="filter-header">
        <h2>聊城非遗名录</h2>
        <div class="search-box">
          <el-input 
            v-model="queryParams.name" 
            placeholder="搜索非遗项目..." 
            class="search-input"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </div>
      </div>

      <el-card class="filter-card" shadow="never">
        <el-form :inline="true" :model="queryParams" class="filter-form">
          <el-form-item label="保护级别">
            <el-radio-group v-model="queryParams.levelCode" @change="handleSearch">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button label="NATIONAL">国家级</el-radio-button>
              <el-radio-button label="PROVINCIAL">省级</el-radio-button>
              <el-radio-button label="MUNICIPAL">市级</el-radio-button>
              <el-radio-button label="COUNTY">县级</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <br/>
          <el-form-item label="所属地区">
            <el-radio-group v-model="queryParams.regionCode" @change="handleSearch">
              <el-radio-button label="">全市</el-radio-button>
              <el-radio-button label="371502">东昌府区</el-radio-button>
              <el-radio-button label="371503">茌平区</el-radio-button>
              <el-radio-button label="371521">阳谷县</el-radio-button>
              <el-radio-button label="371522">东阿县</el-radio-button>
              <el-radio-button label="371523">冠县</el-radio-button>
              <el-radio-button label="371524">莘县</el-radio-button>
              <el-radio-button label="371526">高唐县</el-radio-button>
              <el-radio-button label="371581">临清市</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <!-- 列表展示区 -->
    <div class="list-section">
      <!-- 加载中骨架屏 -->
      <el-row :gutter="20" v-if="loading">
        <el-col :span="6" v-for="i in 12" :key="i" class="project-col">
          <el-skeleton animated style="border-radius:12px;overflow:hidden;">
            <template #template>
              <el-skeleton-item variant="image" style="height:180px;border-radius:12px 12px 0 0;" />
              <div style="padding:16px">
                <el-skeleton-item variant="h3" style="width:70%;" />
                <el-skeleton-item variant="text" style="margin-top:8px;width:50%;" />
              </div>
            </template>
          </el-skeleton>
        </el-col>
      </el-row>

      <!-- 无数据 -->
      <el-empty
        v-else-if="projectList.length === 0"
        description="暂无已审核的非遗项目数据"
        :image-size="120"
        style="padding: 80px 0;"
      />

      <!-- 数据列表 -->
      <template v-else>
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in projectList" :key="item.id" class="project-col">
            <el-card class="project-card" shadow="hover" @click="goDetail(item.id)">
              <div class="cover-wrapper">
                <el-image
                  :src="item.coverImage || 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'"
                  fit="cover"
                  class="cover-img"
                >
                  <template #error>
                    <div class="image-slot" style="display:flex;align-items:center;justify-content:center;height:100%;background:#f5f7fa;color:#909399;">
                      暂无图片
                    </div>
                  </template>
                </el-image>
                <div class="level-badge" :class="(item.levelCode || '').toLowerCase()">
                  {{ getLevelText(item.levelCode) }}
                </div>
              </div>
              <div class="card-info">
                <h3 class="title text-ellipsis">{{ item.name }}</h3>
                <p class="desc multi-ellipsis">{{ item.description || item.summary || '暂无简介' }}</p>
                <div class="meta">
                  <span class="category"><el-icon><Menu /></el-icon> {{ item.categoryName || '未分类' }}</span>
                  <span class="region"><el-icon><Location /></el-icon> {{ item.regionName || '聊城市' }}</span>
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
            @current-change="handleSearch"
          />
        </div>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Location, Menu } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const projectList = ref<any[]>([])
const total = ref(0)

const queryParams = ref({
  current: 1,
  size: 12,
  name: '',
  categoryId: '',
  levelCode: '',
  regionCode: ''
})

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/api/portal/projects', { params: queryParams.value })
    projectList.value = res.records || []
    total.value = res.total || 0
  } catch(e) {} finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.value.current = 1
  loadData()
}

const goDetail = (id: number) => {
  router.push(`/portal/projects/${id}`)
}

const getLevelText = (code: string) => {
  const map: Record<string, string> = { NATIONAL: '国家级', PROVINCIAL: '省级', MUNICIPAL: '市级', COUNTY: '县级' }
  return map[code] || '未知'
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.projects-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 0;
}

.filter-section {
  margin-bottom: 30px;
  
  .filter-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h2 { font-size: 28px; color: $primary-color; margin: 0; letter-spacing: 2px; }
    .search-box { width: 300px; }
  }

  .filter-card {
    border-radius: 8px;
    :deep(.el-form-item) { margin-bottom: 10px; margin-right: 30px; }
    :deep(.el-radio-button__inner) { border: none; border-radius: 4px; padding: 8px 16px; margin-right: 10px; background: transparent; }
    :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
      background-color: $primary-color; color: #fff; box-shadow: none;
    }
  }
}

.list-section {
  min-height: 400px;

  .project-col { margin-bottom: 20px; }

  .project-card {
    border: none;
    border-radius: 12px;
    overflow: hidden;
    cursor: pointer;
    transition: transform 0.3s, box-shadow 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 10px 20px rgba(0,0,0,0.1);
    }

    :deep(.el-card__body) { padding: 0; }

    .cover-wrapper {
      position: relative;
      height: 180px;
      overflow: hidden;

      .cover-img {
        width: 100%; height: 100%; transition: transform 0.5s;
      }
      &:hover .cover-img { transform: scale(1.05); }

      .level-badge {
        position: absolute; top: 10px; left: 10px;
        padding: 4px 10px; border-radius: 15px; font-size: 12px; font-weight: bold; color: #fff;
        backdrop-filter: blur(4px);
        &.national { background: rgba(192, 57, 43, 0.9); }
        &.provincial { background: rgba(211, 84, 0, 0.9); }
        &.municipal { background: rgba(39, 174, 96, 0.9); }
        &.county { background: rgba(41, 128, 185, 0.9); }
      }
    }

    .card-info {
      padding: 16px;
      .title { font-size: 18px; margin: 0 0 8px; color: #333; }
      .desc { font-size: 13px; color: #666; line-height: 1.5; margin: 0 0 15px; height: 39px; }
      .meta {
        display: flex; justify-content: space-between; font-size: 12px; color: #999;
        span { display: flex; align-items: center; gap: 4px; }
      }
    }
  }

  .pagination-wrapper { margin-top: 40px; display: flex; justify-content: center; }
}

.text-ellipsis { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.multi-ellipsis { display: -webkit-box; -webkit-line-clamp: 2; line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
</style>
