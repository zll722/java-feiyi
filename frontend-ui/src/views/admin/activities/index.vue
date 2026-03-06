<template>
  <div class="activity-manage-container">
    <!-- 顶部检索区 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams" class="demo-form-inline">
        <el-form-item label="活动标题">
          <el-input v-model="queryParams.title" placeholder="检索活动标题" clearable />
        </el-form-item>
        
        <el-form-item label="活动类型">
          <el-select v-model="queryParams.type" placeholder="全部类型" clearable style="width: 140px">
            <el-option label="展览" value="EXHIBITION" />
            <el-option label="培训" value="TRAINING" />
            <el-option label="体验工坊" value="WORKSHOP" />
            <el-option label="讲座" value="LECTURE" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>

        <el-form-item label="活动状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="已满员" value="FULL" />
            <el-option label="已结束" value="FINISHED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
          <el-button type="success" :icon="Plus" @click="openAddDrawer">发布活动</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 主表展示区 (考虑到活动的复杂数据，这里保留 Table 展示，但应用大圆角和去边距风格) -->
    <el-card class="table-card">
      <el-table :data="activityList" v-loading="loading" style="width: 100%" stripe>
        <el-table-column prop="title" label="活动标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="关联非遗项目" min-width="150" show-overflow-tooltip />
        <el-table-column label="活动时间" width="280">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }} ~ <br/>
            {{ formatDateTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="报名进度" width="140" align="center">
          <template #default="{ row }">
            <el-progress 
              v-if="row.maxCapacity"
              :percentage="Math.round(row.enrolledCount / row.maxCapacity * 100) || 0" 
              :color="getCustomColor"
              :stroke-width="12"
              :format="() => `${row.enrolledCount}/${row.maxCapacity}`"
            />
            <span v-else>{{ row.enrolledCount }} / 不限人数</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="openEnrollmentsDrawer(row.id, row.title)">报名名单</el-button>
            <el-button link type="primary" :icon="Edit" @click="openEditDrawer(row)" :disabled="row.status !== 'PUBLISHED'">编辑</el-button>
            <el-button link type="warning" :icon="WarnTriangleFilled" @click="handleCancel(row.id)" v-if="row.status === 'PUBLISHED'">下架</el-button>
            <el-button link type="success" :icon="Select" @click="handleFinish(row.id)" v-if="row.status === 'PUBLISHED'">结束</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页器 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>

    <!-- 活动发布/编辑侧边抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      :title="dialogTitle"
      size="650px"
      :destroy-on-close="true"
    >
      <div class="drawer-content">
        <el-form :model="form" ref="formRef" :rules="rules" label-width="100px" label-position="top">
          <el-row :gutter="20">
            <el-col :span="16">
              <el-form-item label="活动标题" prop="title">
                <el-input v-model="form.title" placeholder="请输入活动标题" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="活动类型" prop="type">
                <el-select v-model="form.type" placeholder="请选择" style="width:100%">
                  <el-option label="展览" value="EXHIBITION" />
                  <el-option label="培训" value="TRAINING" />
                  <el-option label="体验工坊" value="WORKSHOP" />
                  <el-option label="讲座" value="LECTURE" />
                  <el-option label="其他" value="OTHER" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="开始时间" prop="startTime">
                <el-date-picker v-model="form.startTime" type="datetime" style="width: 100%" placeholder="选择开始时间" value-format="YYYY-MM-DD HH:mm:ss" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="结束时间" prop="endTime">
                <el-date-picker v-model="form.endTime" type="datetime" style="width: 100%" placeholder="选择结束时间" value-format="YYYY-MM-DD HH:mm:ss" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="活动地点" prop="location">
            <el-input v-model="form.location" placeholder="请输入活动详细地点" />
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="行政区划地区编码" prop="regionCode">
                <el-input v-model="form.regionCode" placeholder="如 370102" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="名额限制 (为空表示不限)" prop="maxCapacity">
                <el-input-number v-model="form.maxCapacity" :min="1" :max="10000" style="width:100%" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="关联非遗项目ID" prop="projectId">
            <el-input-number v-model="form.projectId" :min="1" style="width: 100%" placeholder="可选填关联的非遗项目ID" />
          </el-form-item>

          <el-form-item label="活动描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="4" placeholder="详细介绍" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div style="flex: auto">
          <el-button @click="drawerVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定并发布</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 报名名单内嵌抽屉 -->
    <el-drawer
      v-model="enrollmentDrawerVisible"
      :title="enrollmentDialogTitle"
      size="600px"
      append-to-body
    >
      <div v-loading="enrollmentLoading" style="padding: 20px;">
        <div style="margin-bottom: 20px; display: flex; justify-content: space-between;">
           <el-button type="success" :icon="Download" @click="exportExcel">导出Excel</el-button>
           <el-tag type="info">已报名: {{ enrollmentList.length }}</el-tag>
        </div>
        <el-table :data="enrollmentList" size="small" stripe>
          <el-table-column prop="realName" label="姓名" width="100" />
          <el-table-column prop="phone" label="手机号码" width="140" />
          <el-table-column prop="checkedIn" label="签到状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.checkedIn === 1 ? 'success' : 'info'" size="small">
                {{ row.checkedIn === 1 ? '已签到' : '未签到' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" align="center">
            <template #default="{ row }">
              <el-button link type="primary" v-if="row.checkedIn !== 1" @click="handleCheckIn(row.id)">补签</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Search, Refresh, Plus, Edit, Select, WarnTriangleFilled, View, Download } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

// ==== 数据与分页 ====
const loading = ref(false)
const activityList = ref<any[]>([])
const total = ref(0)
const queryParams = ref({
  current: 1,
  size: 10,
  title: '',
  type: '',
  status: ''
})

// ==== 方法 ====
onMounted(() => {
  getList()
})

const getList = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/api/admin/activities', { params: queryParams.value })
    activityList.value = res.records || []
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
  queryParams.value = { current: 1, size: 10, title: '', type: '', status: '' }
  getList()
}

// ==== 表单与新增/编辑 ====
const drawerVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = ref<any>({
  id: undefined,
  title: '',
  type: 'EXHIBITION',
  description: '',
  startTime: '',
  endTime: '',
  location: '',
  regionCode: '',
  maxCapacity: undefined,
  projectId: undefined
})

const rules = {
  title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  startTime: [{ required: true, message: '选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '选择结束时间', trigger: 'change' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }]
}

const openAddDrawer = () => {
  dialogTitle.value = '发布新活动'
  form.value = {
    id: undefined, title: '', type: 'EXHIBITION', description: '',
    startTime: '', endTime: '', location: '', regionCode: '', maxCapacity: undefined, projectId: undefined
  }
  drawerVisible.value = true
}

const openEditDrawer = (row: any) => {
  dialogTitle.value = '编辑活动'
  form.value = { ...row }
  drawerVisible.value = true
}

const submitForm = () => {
  formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        if (form.value.id) {
          await request.put(`/api/admin/activities/${form.value.id}`, form.value)
          ElMessage.success('修改成功')
        } else {
          await request.post('/api/admin/activities', form.value)
          ElMessage.success('发布成功')
        }
        drawerVisible.value = false
        getList()
      } catch (err) {}
    }
  })
}

// ==== 操作控制 ====
const handleCancel = (id: number) => {
  ElMessageBox.confirm(`确认下架该活动吗？下架后活动不可见且不可更改`, '警告', { type: 'warning' }).then(async () => {
    await request.post(`/api/admin/activities/${id}/cancel`)
    ElMessage.success('已下架')
    getList()
  }).catch(() => {})
}

const handleFinish = (id: number) => {
  ElMessageBox.confirm(`确认该活动已结束吗？`, '提示', { type: 'info' }).then(async () => {
    await request.post(`/api/admin/activities/${id}/finish`)
    ElMessage.success('已结束')
    getList()
  }).catch(() => {})
}

// ==== 报名名单查询与签到 ====
const enrollmentDrawerVisible = ref(false)
const enrollmentDialogTitle = ref('')
const enrollmentLoading = ref(false)
const enrollmentList = ref<any[]>([])
const currentActivityId = ref<number>(0)

const openEnrollmentsDrawer = async (activityId: number, title: string) => {
  currentActivityId.value = activityId
  enrollmentDialogTitle.value = `『${title}』的报名名单`
  enrollmentDrawerVisible.value = true
  fetchEnrollments()
}

const fetchEnrollments = async () => {
  enrollmentLoading.value = true
  try {
    const res: any = await request.get(`/api/admin/activities/${currentActivityId.value}/enrollments`)
    enrollmentList.value = res || []
  } catch (err) {
  } finally {
    enrollmentLoading.value = false
  }
}

const handleCheckIn = async (enrollmentId: number) => {
  try {
    await request.post(`/api/admin/enrollments/${enrollmentId}/check-in`)
    ElMessage.success('补签成功')
    fetchEnrollments()
    getList() // 刷新外层签到总数
  } catch (err) {}
}

const exportExcel = () => {
  // 简易处理下载文件
  const url = `${import.meta.env.VITE_APP_BASE_API || ''}/api/admin/activities/${currentActivityId.value}/enrollments/export`
  window.open(url, '_blank')
}

// ==== UI 渲染辅助 ====
const formatDateTime = (dtStr: string) => {
  if(!dtStr) return ''
  return dtStr.replace('T', ' ')
}

const getTypeText = (type: string) => {
  const map: Record<string, string> = {
    EXHIBITION: '展览', TRAINING: '培训', WORKSHOP: '体验工坊', LECTURE: '讲座', OTHER: '其他'
  }
  return map[type] || '其他'
}

const getTypeTag = (type: string) => {
  const map: Record<string, string> = {
    EXHIBITION: 'primary', TRAINING: 'success', WORKSHOP: 'warning', LECTURE: 'info', OTHER: ''
  }
  return map[type] || 'info'
}

const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    PUBLISHED: 'success', FULL: 'warning', FINISHED: 'info', CANCELLED: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    PUBLISHED: '已发布', FULL: '已满员', FINISHED: '已结束', CANCELLED: '已取消'
  }
  return map[status] || '未知'
}

const getCustomColor = (percentage: number) => {
  if (percentage < 30) {
    return '#67c23a'
  } else if (percentage < 70) {
    return '#e6a23c'
  }
  return '#f56c6c'
}
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.activity-manage-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-card {
  padding: 10px 0 0;
  :deep(.el-form-item) {
    margin-bottom: 16px;
  }
}

.table-card {
  flex: 1;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 15px 0 0;
}

:deep(.el-drawer__header) {
  margin-bottom: 0;
  padding: 20px;
  border-bottom: 1px solid $border-color-light;
  font-family: "Noto Serif SC", serif;
  font-weight: 600;
  color: $primary-color;
}
</style>
