<template>
  <div class="project-manage-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams" class="demo-form-inline">
        <el-form-item label="项目名称">
          <el-input v-model="queryParams.name" placeholder="检索非遗项目" clearable />
        </el-form-item>

        <el-form-item label="所属类别">
          <el-select v-model="queryParams.categoryId" placeholder="全部分类" clearable style="width: 160px">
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

    <div v-loading="loading" class="grid-container">
      <div v-if="projectList.length === 0" class="empty-state">
        <el-empty description="暂无非遗项目数据" />
      </div>

      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" :xl="6" v-for="item in projectList" :key="item.id" class="grid-item">
          <el-card class="project-card hover-card" :body-style="{ padding: '0px' }">
            <div class="card-cover">
              <div v-if="!item.coverImage" class="cover-placeholder" :class="getLevelColorClass(item.level)">
                <span class="level-badge">{{ getLevelText(item.level) }}</span>
              </div>
              <el-image v-else :src="normalizeImageUrl(item.coverImage)" class="real-cover" fit="cover">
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

    <el-drawer
      v-model="drawerVisible"
      :title="dialogTitle"
      size="720px"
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
          <el-form-item label="所属地区" prop="regionCode">
            <el-input v-model="form.regionCode" placeholder="如 370000（山东省）" />
          </el-form-item>
          <el-form-item label="封面图片" prop="coverImage">
            <el-upload
              class="cover-uploader"
              action="/api/media/upload?type=IMAGE"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :before-upload="beforeUpload"
            >
              <img v-if="form.coverImage" :src="normalizeImageUrl(form.coverImage)" class="cover-image" />
              <div v-else class="upload-box cover-box">
                <el-icon class="upload-icon"><Plus /></el-icon>
                <div class="upload-text">上传封面</div>
                <div class="upload-tip">支持 JPG / PNG / GIF / WEBP，单张不超过 5MB</div>
              </div>
            </el-upload>
          </el-form-item>

          <div class="craft-steps-block">
            <div class="block-header">
              <div>
                <div class="block-title">工艺图解</div>
                <div class="block-subtitle">按步骤配置标题、说明和配图，门户详情页会自动展示</div>
              </div>
              <el-button type="primary" plain @click="addCraftStep">新增步骤</el-button>
            </div>

            <div v-if="!form.craftSteps.length" class="empty-steps">
              <el-empty description="暂未配置工艺步骤" />
            </div>

            <div v-else class="craft-step-list">
              <div v-for="(step, index) in form.craftSteps" :key="index" class="craft-step-card">
                <div class="craft-step-head">
                  <span class="craft-step-badge">步骤 {{ index + 1 }}</span>
                  <div class="craft-step-actions">
                    <el-button link type="primary" :disabled="index === 0" @click="moveCraftStep(index, -1)">上移</el-button>
                    <el-button link type="primary" :disabled="index === form.craftSteps.length - 1" @click="moveCraftStep(index, 1)">下移</el-button>
                    <el-button link type="danger" @click="removeCraftStep(index)">删除</el-button>
                  </div>
                </div>
                <el-form-item label="步骤标题">
                  <el-input v-model="step.title" placeholder="如：选料、制胚、上色" />
                </el-form-item>
                <el-form-item label="步骤说明">
                  <el-input v-model="step.content" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="请输入该步骤的说明" />
                </el-form-item>
                <el-form-item label="步骤配图">
                  <el-upload
                    class="step-uploader"
                    action="/api/media/upload?type=IMAGE"
                    :headers="uploadHeaders"
                    :show-file-list="false"
                    :before-upload="beforeUpload"
                    :on-success="(res: any) => handleCraftStepUploadSuccess(res, index)"
                  >
                    <img v-if="step.imageUrl" :src="normalizeImageUrl(step.imageUrl)" class="step-image" />
                    <div v-else class="upload-box step-box">
                      <el-icon class="upload-icon"><Plus /></el-icon>
                      <div class="upload-text">上传步骤图</div>
                      <div class="upload-tip">建议横图，便于前台展示</div>
                    </div>
                  </el-upload>
                </el-form-item>
              </div>
            </div>
          </div>
        </el-form>
      </div>
      <template #footer>
        <div style="flex: auto">
          <el-button @click="drawerVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="submitForm">确定提交</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { Search, Refresh, Plus, Edit, Delete, Select } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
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

const drawerVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const createEmptyCraftStep = (stepNo = 1) => ({ stepNo, title: '', content: '', imageUrl: '' })
const createEmptyForm = () => ({
  id: undefined,
  name: '',
  summary: '',
  categoryId: undefined,
  levelCode: '',
  regionCode: '',
  coverImage: '',
  craftSteps: [createEmptyCraftStep(1)]
})
const form = ref<any>(createEmptyForm())

const rules = {
  name: [{ required: true, message: '项目名称不能为空', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择所属类别', trigger: 'change' }],
  levelCode: [{ required: true, message: '请选择保护级别', trigger: 'change' }],
  regionCode: [{ required: true, message: '请填写所属地区编码', trigger: 'blur' }]
}

const uploadHeaders = {
  Authorization: 'Bearer ' + (localStorage.getItem('token') || '')
}

const normalizeImageUrl = (url?: string) => {
  if (!url) return ''
  const trimmed = url.trim()
  if (!trimmed) return ''
  if (/^https?:\/\//i.test(trimmed)) {
    return trimmed
      .replace(/^http:\/\/localhost:8080/i, window.location.origin)
      .replace(/^http:\/\/127\.0\.0\.1:8080/i, window.location.origin)
  }
  if (trimmed.startsWith('/')) {
    return trimmed
  }
  return `/${trimmed}`
}

const normalizeCraftSteps = (steps?: any[]) => {
  if (!Array.isArray(steps) || !steps.length) {
    return [createEmptyCraftStep(1)]
  }
  return steps.map((step, index) => ({
    stepNo: Number(step?.stepNo) || index + 1,
    title: step?.title || '',
    content: step?.content || '',
    imageUrl: step?.imageUrl || ''
  }))
}

const beforeUpload = (file: any) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) ElMessage.error('上传图片只能是 JPG/PNG/GIF/WEBP 格式!')
  if (!isLt5M) ElMessage.error('不能超过 5MB!')
  return isImage && isLt5M
}

const handleUploadSuccess = (res: any) => {
  if (res.code === 200) {
    form.value.coverImage = normalizeImageUrl(res.data?.fileUrl || res.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

const handleCraftStepUploadSuccess = (res: any, index: number) => {
  if (res.code === 200) {
    form.value.craftSteps[index].imageUrl = normalizeImageUrl(res.data?.fileUrl || res.data)
    ElMessage.success('步骤图片上传成功')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

onMounted(() => {
  getList()
})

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

const resetFormState = async () => {
  form.value = createEmptyForm()
  await nextTick()
  formRef.value?.clearValidate?.()
}

const openAddDrawer = async () => {
  dialogTitle.value = '新增非遗项目'
  await resetFormState()
  drawerVisible.value = true
}

const openEditDrawer = async (row: any) => {
  dialogTitle.value = '编辑非遗项目'
  try {
    const res: any = await request.get(`/api/admin/projects/${row.id}`)
    form.value = {
      id: res.id,
      name: res.name || '',
      summary: res.summary || '',
      categoryId: res.categoryId,
      levelCode: res.levelCode || '',
      regionCode: res.regionCode || '',
      coverImage: normalizeImageUrl(res.coverImage || ''),
      craftSteps: normalizeCraftSteps(res.craftSteps)
    }
    drawerVisible.value = true
    await nextTick()
    formRef.value?.clearValidate?.()
  } catch (error: any) {
    ElMessage.error(error?.message || '获取项目详情失败')
  }
}

const addCraftStep = () => {
  form.value.craftSteps.push(createEmptyCraftStep(form.value.craftSteps.length + 1))
}

const syncCraftStepNo = () => {
  form.value.craftSteps = form.value.craftSteps.map((step: any, index: number) => ({
    ...step,
    stepNo: index + 1
  }))
}

const removeCraftStep = (index: number) => {
  form.value.craftSteps.splice(index, 1)
  if (!form.value.craftSteps.length) {
    form.value.craftSteps = [createEmptyCraftStep(1)]
  }
  syncCraftStepNo()
}

const moveCraftStep = (index: number, offset: number) => {
  const target = index + offset
  if (target < 0 || target >= form.value.craftSteps.length) return
  const list = [...form.value.craftSteps]
  const current = list[index]
  list[index] = list[target]
  list[target] = current
  form.value.craftSteps = list
  syncCraftStepNo()
}

const buildSubmitPayload = () => ({
  ...form.value,
  categoryId: String(form.value.categoryId ?? ''),
  coverImage: form.value.coverImage || '',
  craftSteps: form.value.craftSteps
    .map((step: any, index: number) => ({
      stepNo: index + 1,
      title: step.title?.trim() || '',
      content: step.content?.trim() || '',
      imageUrl: step.imageUrl || ''
    }))
    .filter((step: any) => step.title || step.content || step.imageUrl)
})

const submitForm = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = buildSubmitPayload()
    if (form.value.id) {
      await request.put(`/api/admin/projects/${form.value.id}`, payload)
      ElMessage.success('修改成功')
    } else {
      await request.post('/api/admin/projects', payload)
      ElMessage.success('新增成功')
    }
    drawerVisible.value = false
    getList()
  } catch (error: any) {
    ElMessage.error(error?.message || '保存失败')
  } finally {
    submitting.value = false
  }
}

const handleAudit = (id: number, status: string) => {
  ElMessageBox.confirm('确认审核通过该项目吗？', '审核提示', { type: 'warning' }).then(async () => {
    await request.post(`/api/admin/projects/${id}/audit`, { auditStatus: status })
    ElMessage.success('已审核通过')
    getList()
  }).catch(() => {})
}

const handleDelete = (id: number, name: string) => {
  ElMessageBox.confirm(`确认逻辑删除非遗项目 "${name}" 吗？`, '警告', { type: 'error' }).then(async () => {
    await request.delete(`/api/admin/projects/${id}`)
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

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
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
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
      top: 0;
      left: 0;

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

.bg-national { background-color: #A0301C; }
.bg-provincial { background-color: #3C6370; }
.bg-municipal { background-color: #6C5D4B; }
.bg-county { background-color: #798D65; }
.bg-normal { background-color: #DCD6C8; }

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 10px 0;
}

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

.upload-box {
  border: 1px dashed #d0d7de;
  border-radius: 14px;
  background: linear-gradient(180deg, #fcfcfd 0%, #f7f9fc 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    border-color: #409eff;
    transform: translateY(-1px);
    box-shadow: 0 8px 20px rgba(64, 158, 255, 0.12);
  }
}

.upload-icon {
  font-size: 24px;
  color: #409eff;
  margin-bottom: 10px;
}

.upload-text {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.upload-tip {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
}

.cover-box {
  width: 220px;
  height: 140px;
}

.cover-image {
  width: 220px;
  height: 140px;
  object-fit: cover;
  border-radius: 14px;
  border: 1px solid #e4e7ed;
  display: block;
}

.craft-steps-block {
  margin-top: 12px;
  padding: 18px;
  border-radius: 16px;
  background: #faf8f4;
  border: 1px solid #eee6d9;
}

.block-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.block-title {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}

.block-subtitle {
  margin-top: 4px;
  font-size: 13px;
  color: #909399;
}

.empty-steps {
  padding: 10px 0;
}

.craft-step-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.craft-step-card {
  padding: 16px;
  border-radius: 14px;
  background: #fff;
  border: 1px solid #ebe5da;
}

.craft-step-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.craft-step-badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(230, 162, 60, 0.12);
  color: #c67a12;
  font-size: 13px;
  font-weight: 600;
}

.craft-step-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.step-box {
  width: 220px;
  height: 140px;
}

.step-image {
  width: 220px;
  height: 140px;
  object-fit: cover;
  border-radius: 14px;
  border: 1px solid #e4e7ed;
  display: block;
}
</style>
