<template>
  <div class="project-manage-container">
    <!-- 顶部检索区 (无边框卡片 + 弥散阴影) -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams" class="demo-form-inline">
        <el-form-item label="项目名称">
          <el-input v-model="queryParams.name" placeholder="检索非遗项目" clearable />
        </el-form-item>
        
        <el-form-item label="所属类别">
          <el-select v-model="queryParams.categoryId" placeholder="全部分类" clearable style="width: 160px">
            <!-- 演示写死，实际需拉取字典接口 -->
            <el-option label="传统技艺" :value="8" />
            <el-option label="传统美术" :value="7" />
            <el-option label="民俗" :value="10" />
          </el-select>
        </el-form-item>

        <el-form-item label="保护级别">
          <el-select v-model="queryParams.levelCode" placeholder="全部级别" clearable style="width: 140px">
            <el-option label="国家级" value="NATIONAL" />
            <el-option label="省级" value="PROVINCIAL" />
            <el-option label="市级" value="MUNICIPAL" />
            <el-option label="县级" value="COUNTY" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="审核状态">
          <el-select v-model="queryParams.auditStatus" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
          <el-button type="success" :icon="Plus" @click="openAddDrawer">新增项目</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 网格卡片流数据展示区 (瀑布流卡片) -->
    <div v-loading="loading" class="grid-container">
      <div v-if="projectList.length === 0" class="empty-state">
        <el-empty description="暂无非遗项目数据" />
      </div>
      
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" :xl="6" v-for="item in projectList" :key="item.id" class="grid-item">
          <!-- 自定义类 hover-card 赋予轻微上浮和主要投影动画 -->
          <el-card class="project-card hover-card" :body-style="{ padding: '0px' }">
            <div class="card-cover">
              <div v-if="!item.coverImage" class="cover-placeholder" :class="getLevelColorClass(item.level)">
                <span class="level-badge">{{ getLevelText(item.level) }}</span>
              </div>
              <el-image v-else :src="item.coverImage" class="real-cover" fit="cover">
                <template #error>
                  <div class="cover-placeholder" :class="getLevelColorClass(item.level)">
                    <span class="level-badge">{{ getLevelText(item.level) }}</span>
                  </div>
                </template>
              </el-image>
            </div>
            <div class="card-content">
              <div class="title-row">
                <h3 class="proj-title" :title="item.name">{{ item.name }}</h3>
                <el-tag size="small" :type="getStatusType(item.auditStatus)" round>
                  {{ getStatusText(item.auditStatus) }}
                </el-tag>
              </div>
              <p class="proj-meta">
                <span>类别: {{ item.categoryName || '未知' }}</span>
                <span class="divider">|</span>
                <span>地区: {{ item.regionName || '全省' }}</span>
              </p>
              
              <!-- 标签列表 -->
              <div class="tag-list" v-if="item.tags && item.tags.length > 0">
                <el-tag v-for="tag in item.tags.slice(0, 3)" :key="tag" size="small" type="info" class="meta-tag">{{ tag }}</el-tag>
                <span v-if="item.tags.length > 3" class="more-tag">...</span>
              </div>
              
              <div class="card-actions">
                <el-tooltip content="编辑项目" placement="top">
                  <el-button link type="primary" :icon="Edit" @click="openEditDrawer(item)" />
                </el-tooltip>
                <el-tooltip content="审核通过" placement="top" v-if="item.auditStatus === 'PENDING'">
                  <el-button link type="success" :icon="Select" @click="handleAudit(item.id, 'APPROVED')" />
                </el-tooltip>
                <el-tooltip content="删除项目" placement="top">
                  <el-button link type="danger" :icon="Delete" @click="handleDelete(item.id, item.name)" />
                </el-tooltip>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 分页器 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :page-sizes="[12, 24, 36, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="getList"
        @current-change="getList"
      />
    </div>

    <!-- 侧边抽屉表单 (代替传统 Dialog) -->
    <el-drawer
      v-model="drawerVisible"
      :title="dialogTitle"
      size="600px"
      :destroy-on-close="true"
    >
      <div class="drawer-content">
        <el-form :model="form" ref="formRef" :rules="rules" label-width="100px">
          <el-form-item label="项目名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入非遗项目名称" />
          </el-form-item>
          <el-form-item label="项目简介" prop="summary">
            <el-input v-model="form.summary" type="textarea" :rows="4" placeholder="简要描述非遗项目" />
          </el-form-item>
          <el-form-item label="所属类别" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择非遗类别" style="width: 100%">
              <el-option label="传统技艺" :value="8" />
              <el-option label="传统美术" :value="7" />
              <el-option label="民俗" :value="10" />
            </el-select>
          </el-form-item>
          <el-form-item label="保护级别" prop="levelCode">
            <el-select v-model="form.levelCode" placeholder="请选择级别" style="width: 100%">
              <el-option label="国家级" value="NATIONAL" />
              <el-option label="省级" value="PROVINCIAL" />
              <el-option label="市级" value="MUNICIPAL" />
              <el-option label="县级" value="COUNTY" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属地区（行政编码）" prop="regionCode">
            <el-input v-model="form.regionCode" placeholder="如 370000（山东省）" />
          </el-form-item>
          <el-form-item label="封面图片" prop="coverImage">
            <el-upload
              class="avatar-uploader"
              action="/api/media/upload?type=IMAGE"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :before-upload="beforeUpload"
            >
              <img v-if="form.coverImage" :src="form.coverImage" class="avatar" style="width: 160px; height: 120px; object-fit: cover; border: 1px dashed #d9d9d9; border-radius: 6px;" />
              <el-icon v-else class="avatar-uploader-icon" style="font-size: 28px; width: 160px; height: 120px; border: 1px dashed #d9d9d9; border-radius: 6px; line-height: 120px; text-align: center; cursor: pointer; color: #8c939d;"><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div style="flex: auto">
          <el-button @click="drawerVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定提交</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Search, Refresh, Plus, Edit, Delete, Select } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

// ==== 数据与分页 ====
const loading = ref(false)
const projectList = ref<any[]>([])
const total = ref(0)
const queryParams = ref({
  current: 1,
  size: 12,
  name: '',
  categoryId: '',
  levelCode: '',
  auditStatus: ''
})

// ==== 抽屉表单相关 ====
const drawerVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = ref<any>({
  id: undefined,
  name: '',
  summary: '',
  categoryId: undefined,
  levelCode: '',
  regionCode: '',
  coverImage: ''
})

const rules = {
  name: [{ required: true, message: '项目名称不能为空', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择所属类别', trigger: 'change' }],
  levelCode: [{ required: true, message: '请选择保护级别', trigger: 'change' }],
  regionCode: [{ required: true, message: '请填写所属地区编码', trigger: 'blur' }]
}

const uploadHeaders = {
  Authorization: 'Bearer ' + localStorage.getItem('token')
}

const beforeUpload = (file: any) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/gif'
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) ElMessage.error('上传图片只能是 JPG/PNG/GIF 格式!')
  if (!isLt5M) ElMessage.error('不能超过 5MB!')
  return isImage && isLt5M
}

const handleUploadSuccess = (res: any) => {
  if (res.code === 200) {
    form.value.coverImage = res.data.fileUrl || res.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

// ==== 生命周期函数 ====
onMounted(() => {
  getList()
})

// ==== 方法 ====
const getList = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/api/admin/projects', { params: queryParams.value })
    projectList.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.value.current = 1
  getList()
}

const resetQuery = () => {
  queryParams.value = {
    current: 1,
    size: 12,
    name: '',
    categoryId: '',
    levelCode: '',
    auditStatus: ''
  }
  getList()
}

// 打开新增抽屉
const openAddDrawer = () => {
  dialogTitle.value = '新增非遗项目'
  form.value = { id: undefined, name: '', summary: '', categoryId: undefined, levelCode: '', regionCode: '', coverImage: '' }
  drawerVisible.value = true
}

// 打开编辑抽屉：调用详情接口获取完整字段（列表VO不含categoryId/levelCode/regionCode）
const openEditDrawer = async (row: any) => {
  dialogTitle.value = '编辑非遗项目'
  drawerVisible.value = true
  try {
    const res: any = await request.get(`/api/admin/projects/${row.id}`)
    form.value = {
      id: res.id,
      name: res.name,
      summary: res.summary || '',
      categoryId: res.categoryId,
      levelCode: res.levelCode || '',
      regionCode: res.regionCode || '',
      coverImage: res.coverImage || ''
    }
  } catch {
    ElMessage.error('获取项目详情失败')
  }
}

// 提交表单
const submitForm = () => {
  formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        if (form.value.id) {
          await request.put(`/api/admin/projects/${form.value.id}`, form.value)
          ElMessage.success('修改成功')
        } else {
          await request.post('/api/admin/projects', form.value)
          ElMessage.success('新增成功')
        }
        drawerVisible.value = false
        getList()
      } catch (err) {}
    }
  })
}

// 审核通过操作
const handleAudit = (id: number, status: string) => {
  ElMessageBox.confirm('确认审核通过该项目吗？', '审核提示', { type: 'warning' }).then(async () => {
    await request.post(`/api/admin/projects/${id}/audit`, { auditStatus: status })
    ElMessage.success('已审核通过')
    getList()
  }).catch(() => {})
}

// 删除项目
const handleDelete = (id: number, name: string) => {
  ElMessageBox.confirm(`确认逻辑删除非遗项目 "${name}" 吗？`, '警告', { type: 'error' }).then(async () => {
    await request.delete(`/api/admin/projects/${id}`)
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

// ==== UI 渲染辅助方法 ====
const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '待审核',
    APPROVED: '审核通过',
    REJECTED: '已驳回'
  }
  return map[status] || '未知'
}

const getLevelText = (level: string) => {
  const map: Record<string, string> = {
    NATIONAL: '国家级',
    PROVINCIAL: '省级',
    MUNICIPAL: '市级',
    COUNTY: '县级'
  }
  return map[level] || '未知级别'
}

// 模拟封面纯色背景块
const getLevelColorClass = (level: string) => {
  const map: Record<string, string> = {
    NATIONAL: 'bg-national',
    PROVINCIAL: 'bg-provincial',
    MUNICIPAL: 'bg-municipal',
    COUNTY: 'bg-county'
  }
  return map[level] || 'bg-normal'
}
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.project-manage-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-card {
  padding: 10px 0 0;
  
  /* 覆盖 el-form-item 底部 margin */
  :deep(.el-form-item) {
    margin-bottom: 16px;
  }
}

.grid-container {
  flex: 1;
}

.empty-state {
  padding: 60px 0;
  background: white;
  border-radius: $border-radius-large;
}

.grid-item {
  margin-bottom: 20px;
}

/* 瀑布流卡片设计 */
.project-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  
  .card-cover {
    height: 140px;
    position: relative;
    overflow: hidden;
    
    .cover-placeholder {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: flex-end;
      justify-content: flex-end;
      padding: 12px;
      position: relative;
      
      &::after {
        content: '';
        position: absolute;
        top: 0; left: 0; right: 0; bottom: 0;
        background: linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(0,0,0,0.2) 100%);
      }
      
      .level-badge {
        position: relative;
        z-index: 2;
        color: white;
        background: rgba(0,0,0,0.5);
        padding: 4px 10px;
        border-radius: 12px;
        font-size: 12px;
        backdrop-filter: blur(4px);
      }
    }
    
    .real-cover {
      width: 100%;
      height: 100%;
      position: absolute;
      top: 0; left: 0;
      
      :deep(.el-image__inner) {
        border-radius: $border-radius-base $border-radius-base 0 0;
        transition: transform 0.3s ease;
      }
    }
  }

  .card-content {
    padding: 16px;
    flex: 1;
    display: flex;
    flex-direction: column;

    .title-row {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 8px;

      .proj-title {
        margin: 0;
        font-size: 16px;
        color: $text-primary;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        flex: 1;
        margin-right: 8px;
        font-family: "Noto Serif SC", serif;
      }
    }

    .proj-meta {
      font-size: 12px;
      color: $text-secondary;
      margin: 0 0 12px;
      display: flex;
      align-items: center;

      .divider {
        margin: 0 8px;
        color: $border-color;
      }
    }
    
    .tag-list {
      margin-bottom: 16px;
      .meta-tag {
        margin-right: 6px;
        border: none;
        background-color: $bg-color;
      }
      .more-tag {
        font-size: 12px;
        color: $text-secondary;
      }
    }

    .card-actions {
      margin-top: auto;
      display: flex;
      justify-content: flex-end;
      border-top: 1px dashed $border-color-light;
      padding-top: 10px;
    }
  }
}

/* 占位背景色系方案（国风）*/
.bg-national { background-color: #A0301C; } /* 故宫红深色 */
.bg-provincial { background-color: #3C6370; } /* 苍筤青 */
.bg-municipal { background-color: #6C5D4B; } /* 沉香褐 */
.bg-county { background-color: #798D65; }    /* 柳染绿 */
.bg-normal { background-color: #DCD6C8; }

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 10px 0;
}

/* 抽屉样式调整 */
:deep(.el-drawer) {
  .el-drawer__header {
    margin-bottom: 0;
    padding: 20px;
    border-bottom: 1px solid $border-color-light;
    font-family: "Noto Serif SC", serif;
    font-weight: 600;
    color: $primary-color;
  }
  .drawer-content {
    padding: 20px;
  }
}
</style>
