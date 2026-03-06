<template>
  <div class="user-clues" v-loading="loading">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <span>我的上报线索</span>
          <el-button type="primary" :icon="Plus" @click="handleAdd">上报新线索</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="线索名称">
          <el-input v-model="queryParams.name" placeholder="请输入线索名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table :data="clueList" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="name" label="线索名称" min-width="160" />
        <el-table-column prop="categoryId" label="类别ID" width="80" align="center" />
        <el-table-column prop="regionCode" label="所在地区" width="120" align="center" />
        <el-table-column prop="createTime" label="上报时间" width="170" align="center" />
        <el-table-column label="审核状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="scope">
            <el-button type="primary" link @click="handleView(scope.row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>

    <!-- 上报弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="线索名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入线索名称" />
        </el-form-item>
        <el-form-item label="类别" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择类别" style="width: 100%">
            <el-option label="传统技艺" :value="1" />
            <el-option label="传统音乐" :value="2" />
            <el-option label="民间文学" :value="3" />
            <el-option label="传统舞蹈" :value="4" />
            <el-option label="其他" :value="9" />
          </el-select>
        </el-form-item>
        <el-form-item label="所在地区" prop="regionCode">
          <el-input v-model="form.regionCode" placeholder="如：山东省济南市" />
        </el-form-item>
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="form.contactInfo" placeholder="手机号或邮箱，以便工作人员联系" />
        </el-form-item>
        <el-form-item label="详细描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请详细描述该非遗线索..." />
        </el-form-item>
        <el-form-item label="相关图片" prop="images">
          <el-upload
            class="clue-uploader"
            action="/api/media/upload?type=IMAGE"
            :headers="uploadHeaders"
            list-type="picture-card"
            :limit="5"
            :on-success="handleUploadSuccess"
            :on-remove="handleUploadRemove"
            :before-upload="beforeUpload"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">最多上传5张图片，每张不超过5MB</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">提交上报</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情弹窗 -->
    <el-dialog title="线索详情" v-model="viewDialogVisible" width="600px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="线索名称">{{ viewForm.name }}</el-descriptions-item>
        <el-descriptions-item label="所在地区">{{ viewForm.regionCode }}</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ viewForm.contactInfo }}</el-descriptions-item>
        <el-descriptions-item label="上报时间">{{ viewForm.createTime }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="getStatusType(viewForm.status)">{{ getStatusText(viewForm.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="详细描述" :span="2">{{ viewForm.description }}</el-descriptions-item>
        <el-descriptions-item label="审核备注" :span="2" v-if="viewForm.auditRemark">{{ viewForm.auditRemark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const clueList = ref<any[]>([])
const total = ref(0)
const saving = ref(false)

const queryParams = ref({
  current: 1,
  size: 10,
  name: '',
  status: ''
})

const getList = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/api/user/clues', { params: queryParams.value })
    clueList.value = res?.records || []
    total.value = res?.total || 0
  } catch (e) {
    clueList.value = []
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.value.current = 1; getList() }
const resetQuery = () => {
  queryParams.value = { current: 1, size: 10, name: '', status: '' }
  getList()
}

// 上报弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('上报新线索')
const formRef = ref()
const form = ref<any>({
  name: '', categoryId: '', regionCode: '', contactInfo: '', description: '', images: []
})

const rules = {
  name: [{ required: true, message: '请输入线索名称', trigger: 'blur' }],
  description: [{ required: true, message: '请填写详细描述', trigger: 'blur' }],
  contactInfo: [{ required: true, message: '请填写联系方式', trigger: 'blur' }]
}

const handleAdd = () => {
  form.value = { name: '', categoryId: '', regionCode: '', contactInfo: '', description: '', images: [] }
  dialogTitle.value = '上报新线索'
  dialogVisible.value = true
}

const uploadHeaders = { Authorization: 'Bearer ' + localStorage.getItem('token') }

const beforeUpload = (file: any) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) ElMessage.error('只能上传图片格式!')
  if (!isLt5M) ElMessage.error('图片大小不能超过 5MB!')
  return isImage && isLt5M
}

const handleUploadSuccess = (res: any) => {
  if (res.code === 200) {
    const data = res?.data || res
    if (data?.fileUrl) {
      form.value.images = [...(form.value.images || []), data.fileUrl]
    }
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

const handleUploadRemove = (_file: any, fileList: any[]) => {
  form.value.images = fileList.map((f: any) => f.response?.data?.fileUrl || f.url).filter(Boolean)
}

const handleSubmit = () => {
  formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      saving.value = true
      try {
        await request.post('/api/user/clues', {
          ...form.value,
          images: (form.value.images || []).join(',')
        })
        ElMessage.success('上报成功，请等待管理员审核！')
        dialogVisible.value = false
        getList()
      } finally {
        saving.value = false
      }
    }
  })
}

// 查看详情
const viewDialogVisible = ref(false)
const viewForm = ref<any>({})

const handleView = (row: any) => {
  viewForm.value = { ...row }
  viewDialogVisible.value = true
}

const getStatusType = (status: string): any => {
  const map: Record<string, string> = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}
const getStatusText = (status: string) => {
  const map: Record<string, string> = { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回' }
  return map[status] || status
}

onMounted(() => { getList() })
</script>

<style lang="scss" scoped>
.user-clues {
  .header {
    display: flex; align-items: center; justify-content: space-between;
    font-size: 16px; font-weight: bold;
  }
  .search-form { margin-bottom: 16px; }
  .pagination-container {
    display: flex; justify-content: flex-end; margin-top: 16px;
  }
  .clue-uploader {
    :deep(.el-upload--picture-card) { width: 80px; height: 80px; line-height: 80px; }
  }
}
</style>
