<template>
  <div class="banners-container">
    <el-card class="action-card" style="margin-bottom: 20px;">
      <el-button type="primary" @click="handleAdd" icon="Plus">新增轮播图</el-button>
    </el-card>

    <el-card class="list-card">
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column label="轮播图" width="200" align="center">
          <template #default="{ row }">
            <el-image 
              style="width: 160px; height: 90px; border-radius: 4px;" 
              :src="row.imageUrl" 
              :preview-src-list="[row.imageUrl]"
              fit="cover"
              preview-teleported
            />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题/描述" min-width="150" />
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="(val: any) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" align="center" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" link icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题/描述" prop="title">
          <el-input v-model="form.title" placeholder="请输入简短描述" />
        </el-form-item>
        <el-form-item label="图片传图" prop="imageUrl">
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <img v-if="form.imageUrl" :src="form.imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="tip-text" style="width: 100%;">点击虚线框上传本地图片。</div>
        </el-form-item>
        <el-form-item label="跳转链接" prop="linkUrl">
          <el-input v-model="form.linkUrl" placeholder="点击轮播图跳转的链接(可选)" />
        </el-form-item>
        <el-form-item label="排序权重" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
           <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { listAllBanners, saveBanner, updateBanner, deleteBanner, updateBannerStatus } from '@/api/sysBanner'

const loading = ref(false)
const tableData = ref<any[]>([])
const selectedIds = ref<number[]>([])

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await listAllBanners()
    tableData.value = Array.isArray(res) ? res : []
  } catch (error) {
    ElMessage.error('网络错误')
  } finally {
    loading.value = false
  }
}

const handleStatusChange = async (row: any, val: any) => {
  try {
    await updateBannerStatus(row.id, val)
    ElMessage.success('修改状态成功')
  } catch (err) {
    row.status = val === 1 ? 0 : 1
  }
}

const dialogVisible = ref(false)
const dialogTitle = ref('新增轮播图')
const formRef = ref<FormInstance>()
const form = reactive({
  id: undefined,
  title: '',
  imageUrl: '',
  linkUrl: '',
  sortOrder: 0,
  status: 1
})
const rules = reactive<FormRules>({
  imageUrl: [{ required: true, message: '请输入图片链接', trigger: 'blur' }]
})

const handleAdd = () => {
  dialogTitle.value = '新增轮播图'
  form.id = undefined
  form.title = ''
  form.imageUrl = ''
  form.linkUrl = ''
  form.sortOrder = 0
  form.status = 1
  dialogVisible.value = true
}

const uploadUrl = (import.meta.env.VITE_APP_BASE_API || '') + '/api/media/upload?type=IMAGE'
const uploadHeaders = computed(() => {
  return { Authorization: 'Bearer ' + localStorage.getItem('token') }
})

const handleUploadSuccess = (res: any) => {
  if (res.code === 200) {
    form.imageUrl = res.data.fileUrl
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

const beforeUpload = (file: any) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
  }
  return isImage
}

const handleEdit = (row: any) => {
  dialogTitle.value = '修改轮播图'
  form.id = row.id
  form.title = row.title
  form.imageUrl = row.imageUrl
  form.linkUrl = row.linkUrl
  form.sortOrder = row.sortOrder
  form.status = row.status
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await updateBanner(form.id, form)
        } else {
          await saveBanner(form)
        }
        ElMessage.success('保存成功')
        dialogVisible.value = false
        loadData()
      } catch (err) {}
    }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确认删除轮播图：${row.title || '无标题'} 吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteBanner(row.id)
      ElMessage.success('删除成功')
      loadData()
    }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.banners-container { padding: 20px; }
.tip-text { color: #999; font-size: 12px; margin-top: 4px; line-height: 1.4; }

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}

.avatar {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
}
</style>
