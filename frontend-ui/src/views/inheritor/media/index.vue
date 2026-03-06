<template>
  <div class="app-container">
    <el-card>
      <div class="header-action">
        <h3>数字资产管理</h3>
        <el-button type="primary" :icon="Plus" @click="handleAdd">上传资产</el-button>
      </div>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="demo-form-inline">
        <el-form-item label="资料标题">
          <el-input v-model="queryParams.title" placeholder="请输入标题" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.type" placeholder="全部" clearable style="width:120px">
            <el-option label="图片" value="IMAGE" />
            <el-option label="视频" value="VIDEO" />
            <el-option label="文档" value="DOCUMENT" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table v-loading="loading" :data="mediaList" border stripe>
         <el-table-column label="ID" prop="id" width="80" align="center" />
         <el-table-column label="预览" width="120" align="center">
           <template #default="scope">
             <el-image v-if="scope.row.type === 'IMAGE'" :src="scope.row.fileUrl" style="width:80px;height:60px" fit="cover" />
             <el-tag v-else :type="scope.row.type === 'VIDEO' ? 'danger' : 'info'">{{ scope.row.type }}</el-tag>
           </template>
         </el-table-column>
         <el-table-column label="标题" prop="title" min-width="150" />
         <el-table-column label="类型" prop="type" width="100" align="center" />
         <el-table-column label="审核状态" prop="auditStatus" width="100" align="center">
           <template #default="scope">
             <el-tag :type="getStatusType(scope.row.auditStatus)">{{ getStatusText(scope.row.auditStatus) }}</el-tag>
           </template>
         </el-table-column>
         <el-table-column label="创建时间" prop="createTime" width="160" align="center" />
         <el-table-column label="操作" width="150" align="center">
           <template #default="scope">
             <el-button link type="primary" @click="handleUpdate(scope.row)">编辑</el-button>
             <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
           </template>
         </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-show="total > 0"
          :total="total"
          :current-page="queryParams.current"
          :page-size="queryParams.size"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>

    <!-- 表单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="资料类型" prop="type">
          <el-select v-model="form.type" placeholder="选择类型" style="width:100%" :disabled="!!form.id">
             <el-option label="图片" value="IMAGE" />
             <el-option label="视频" value="VIDEO" />
             <el-option label="文档" value="DOCUMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联项目" prop="projectId">
           <el-input v-model="form.projectId" placeholder="如有项目关联请输入项目ID" />
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入资料标题" />
        </el-form-item>
        <el-form-item label="上传文件" prop="fileUrl">
          <el-upload
            class="avatar-uploader"
            :action="`/api/media/upload?type=${form.type}`"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <div v-if="form.fileUrl" style="width: 120px; height: 120px; border: 1px dashed #d9d9d9; border-radius: 6px; display: flex; align-items: center; justify-content: center; overflow: hidden; position: relative; cursor: pointer;">
               <img v-if="form.type === 'IMAGE'" :src="form.fileUrl" style="width: 100%; height: 100%; object-fit: cover;" />
               <video v-else-if="form.type === 'VIDEO'" :src="form.fileUrl" style="width: 100%; height: 100%; object-fit: cover;" />
               <el-icon v-else style="font-size: 40px; color: #8c939d;"><Document /></el-icon>
            </div>
            <el-icon v-else class="avatar-uploader-icon" style="font-size: 28px; width: 120px; height: 120px; border: 1px dashed #d9d9d9; border-radius: 6px; line-height: 120px; text-align: center; color: #8c939d; cursor: pointer;"><Plus /></el-icon>
          </el-upload>
          <div style="margin-top: 8px; width: 100%;"><el-input v-model="form.fileUrl" placeholder="或直接输入文件链接" /></div>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" :rows="3" v-model="form.description" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Plus, Document } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
// @ts-ignore
import { getMyMedia, createMedia, updateMedia, deleteMedia } from '@/api/inheritor/media'

const loading = ref(false)
const mediaList = ref([])
const total = ref(0)
const queryParams = ref({
  current: 1,
  size: 10,
  title: undefined,
  type: undefined
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = ref<any>({
  id: undefined,
  projectId: undefined,
  type: 'IMAGE',
  title: '',
  description: '',
  fileUrl: '',
  fileName: '',
  fileSize: 0
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  fileUrl: [{ required: true, message: '请上传或输入文件链接', trigger: 'blur' }]
}

const uploadHeaders = {
  Authorization: 'Bearer ' + localStorage.getItem('token')
}

const beforeUpload = (file: any) => {
  const isLt50M = file.size / 1024 / 1024 < 50
  if (!isLt50M) ElMessage.error('上传文件大小不能超过 50MB!')
  return isLt50M
}

const handleUploadSuccess = (res: any, file: any) => {
  if (res.code === 200) {
    form.value.fileUrl = res.data.fileUrl || res.data
    form.value.fileName = res.data.fileName || file.name || '未命名文件'
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

const getStatusText = (status: string) => {
  return { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回' }[status] || status
}
const getStatusType = (status: string): any => {
  return { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }[status] || 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const res: any = await getMyMedia(queryParams.value)
    mediaList.value = res.records
    total.value = res.total
  } catch (e) {} finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.value.current = 1; getList() }
const resetQuery = () => { queryParams.value.title = undefined; queryParams.value.type = undefined; handleQuery() }

const handleAdd = () => {
  form.value = {
    id: undefined, projectId: undefined, type: 'IMAGE', title: '', description: '', fileUrl: ''
  }
  dialogTitle.value = '上传数字资产'
  dialogVisible.value = true
}

const handleUpdate = (row: any) => {
  form.value = { ...row }
  dialogTitle.value = '编辑数字资产'
  dialogVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  if (form.value.id) {
    await updateMedia(form.value.id, form.value)
    ElMessage.success('修改成功')
  } else {
    await createMedia(form.value)
    ElMessage.success('发布成功')
  }
  dialogVisible.value = false
  getList()
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`是否确定删除资料 "${row.title}"？`, '警告', { type: 'warning' }).then(async () => {
    await deleteMedia(row.id)
    ElMessage.success('删除成功')
    getList()
  })
}

onMounted(() => getList())
</script>

<style scoped>
.header-action { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.header-action h3 { margin: 0; }
.pagination-container { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
