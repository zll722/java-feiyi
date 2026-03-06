<template>
  <div class="app-container">
    <el-card>
      <div class="header-action">
        <h3>作品档案簿</h3>
        <el-button type="primary" :icon="Plus" @click="handleAdd">登记新作品</el-button>
      </div>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="demo-form-inline">
        <el-form-item label="作品名称">
          <el-input v-model="queryParams.title" placeholder="请输入作品名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table v-loading="loading" :data="artworkList" border stripe>
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="封面照" width="120" align="center">
          <template #default="scope">
            <el-image 
              style="width: 80px; height: 60px; border-radius: 4px;"
              :src="getFirstImage(scope.row.images)" 
              fit="cover" />
          </template>
        </el-table-column>
        <el-table-column label="作品名称" prop="title" min-width="150" show-overflow-tooltip />
        <el-table-column label="创作年份" prop="createYear" width="100" align="center" />
        <el-table-column label="关联项目" prop="projectName" min-width="150" />
        <el-table-column label="浏览量" prop="viewCount" width="80" align="center" />
        <el-table-column label="创建时间" prop="createTime" width="160" align="center" />
        <el-table-column label="操作" width="180" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="handleUpdate(scope.row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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
        <el-form-item label="作品名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="创作年份" prop="createYear">
           <el-input-number v-model="form.createYear" :min="1900" :max="2099" />
        </el-form-item>
        <el-form-item label="关联项目" prop="projectId">
           <el-select v-model="form.projectId" placeholder="选择关联的非遗项目" clearable style="width:100%">
             <el-option v-for="p in myProjects" :key="p.id" :label="p.name" :value="p.id" />
           </el-select>
        </el-form-item>
        <el-form-item label="作品图片" prop="images">
          <el-upload
            class="avatar-uploader"
            action="/api/media/upload?type=IMAGE"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <img v-if="getUploadedImage(form.images)" :src="getUploadedImage(form.images)" class="avatar" style="width: 120px; height: 120px; object-fit: cover; border: 1px dashed #d9d9d9; border-radius: 6px;" />
            <el-icon v-else class="avatar-uploader-icon" style="font-size: 28px; width: 120px; height: 120px; border: 1px dashed #d9d9d9; border-radius: 6px; line-height: 120px; text-align: center;"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="作品描述" prop="description">
          <el-input type="textarea" :rows="4" v-model="form.description" placeholder="请输入作品详细描述" />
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
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyArtworks, createArtwork, updateArtwork, deleteArtwork } from '@/api/inheritor/artwork'
// @ts-ignore
import request from '@/utils/request'

const loading = ref(false)
const artworkList = ref([])
const total = ref(0)
const queryParams = ref({
  current: 1,
  size: 10,
  title: undefined
})

const myProjects = ref<any[]>([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = ref<any>({
  id: undefined,
  title: '',
  createYear: new Date().getFullYear(),
  projectId: undefined,
  images: '',
  description: ''
})

const rules = {
  title: [{ required: true, message: '请输入作品名称', trigger: 'blur' }]
}

const getFirstImage = (imgStr: string) => {
  if (!imgStr) return 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'
  try {
    const list = JSON.parse(imgStr)
    return Array.isArray(list) && list.length > 0 ? list[0] : imgStr
  } catch (e) {
    return imgStr
  }
}

const getUploadedImage = (imgStr: string) => {
  if (!imgStr || imgStr === '[]') return ''
  try {
    const list = JSON.parse(imgStr)
    return Array.isArray(list) && list.length > 0 ? list[0] : imgStr
  } catch (e) {
    return imgStr
  }
}

const uploadHeaders = {
  Authorization: 'Bearer ' + localStorage.getItem('token')
}

const beforeUpload = (file: any) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/gif'
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) ElMessage.error('上传图片只能是 JPG/PNG/GIF 格式!')
  if (!isLt5M) ElMessage.error('上传图片大小不能超过 5MB!')
  return isImage && isLt5M
}

const handleUploadSuccess = (res: any) => {
  if (res.code === 200) {
    const url = res.data.fileUrl || res.data
    form.value.images = JSON.stringify([url])
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

const getList = async () => {
  loading.value = true
  try {
    const res: any = await getMyArtworks(queryParams.value)
    artworkList.value = res.records
    total.value = res.total
  } catch (err) { } finally {
    loading.value = false
  }
}

const loadMyProjects = async () => {
  try {
     const res: any = await request.get('/api/inheritor/profile/me')
     if(res && res.projects) {
        myProjects.value = res.projects.map((p: any) => ({ id: p.projectId, name: p.projectName }))
     }
  } catch (e) {}
}

const handleQuery = () => {
  queryParams.value.current = 1
  getList()
}

const resetQuery = () => {
  queryParams.value.title = undefined
  handleQuery()
}

const handleAdd = () => {
  form.value = {
    id: undefined,
    title: '',
    createYear: new Date().getFullYear(),
    projectId: undefined,
    images: '[]',
    description: ''
  }
  dialogTitle.value = '登记新作品'
  dialogVisible.value = true
}

const handleUpdate = (row: any) => {
  form.value = { ...row }
  dialogTitle.value = '编辑作品档案'
  dialogVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  if (form.value.id) {
    await updateArtwork(form.value.id, form.value)
    ElMessage.success('修改成功')
  } else {
    await createArtwork(form.value)
    ElMessage.success('登记成功')
  }
  dialogVisible.value = false
  getList()
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`是否确定删除作品 "${row.title}"？`, '警告', { type: 'warning' }).then(async () => {
    await deleteArtwork(row.id)
    ElMessage.success('删除成功')
    getList()
  })
}

onMounted(() => {
  getList()
  loadMyProjects()
})
</script>

<style scoped>
.header-action { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.header-action h3 { margin: 0; }
.pagination-container { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
