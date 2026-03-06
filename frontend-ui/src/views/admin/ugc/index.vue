<template>
  <div class="ugc-manage-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="项目ID">
          <el-input v-model="queryParams.projectId" placeholder="非遗项目ID" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.type" placeholder="全部类型" clearable style="width: 140px">
            <el-option label="老照片 (PHOTO)" value="PHOTO" />
            <el-option label="小故事 (STORY)" value="STORY" />
          </el-select>
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="正常显示" :value="1" />
            <el-option label="已驳回/隐藏" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" style="margin-top: 20px;">
      <el-table :data="tableData" v-loading="loading" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column label="供稿用户" width="160">
          <template #default="{ row }">
            {{ row.username }} 
            <div style="font-size: 12px; color: #999;">UID: {{ row.userId }}</div>
          </template>
        </el-table-column>
        <el-table-column label="关联非遗项目" width="180">
          <template #default="{ row }">
            {{ row.projectName || '未知项目' }}
            <br />
            <el-tag size="small" type="info">ID: {{ row.projectId }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === 'PHOTO' ? 'success' : 'warning'">{{ row.type === 'PHOTO' ? '老照片' : '小故事' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="内容展示" min-width="250">
          <template #default="{ row }">
            <div style="margin-bottom: 5px; font-weight: 500;" v-if="row.content">{{ row.content }}</div>
            <div v-if="row.images">
               <el-image 
                 v-for="(img, idx) in parseImages(row.images)" 
                 :key="idx"
                 :src="img" 
                 :preview-src-list="parseImages(row.images)"
                 :initial-index="idx"
                 preview-teleported
                 style="width: 60px; height: 60px; margin-right: 5px; border-radius: 4px;"
                 fit="cover"
               />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="正常"
              inactive-text="隐藏"
              inline-prompt
              @change="(val: any) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="160" align="center" />
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="danger" link icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination" style="display: flex; justify-content: flex-end; margin-top: 20px;">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :total="total"
          layout="total, prev, pager, next, jumper"
          @current-change="handleQuery"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUgcPage, updateUgcStatus, deleteUgc } from '@/api/ugc'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const queryParams = ref({
  current: 1,
  size: 10,
  projectId: '',
  type: '',
  status: undefined
})

const selectedIds = ref<number[]>([])
const handleSelectionChange = (val: any) => {
  selectedIds.value = val.map((item: any) => item.id)
}

const handleQuery = async () => {
  loading.value = true
  try {
    const params: any = { ...queryParams.value }
    if (!params.projectId) {
      delete params.projectId
    }
    if (params.content === '') Reflect.deleteProperty(params, 'content')
    if (params.status === '') Reflect.deleteProperty(params, 'status')
    const res: any = await getUgcPage(params)
    // axios interceptor already unwraps res.data
    tableData.value = res.records || []
    total.value = res.total || 0
  } catch (e) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  queryParams.value = { current: 1, size: 10, projectId: '', type: '', status: undefined }
  handleQuery()
}

const handleStatusChange = async (row: any, val: any) => {
  try {
    await updateUgcStatus(row.id, val)
    ElMessage.success(val === 1 ? '已恢复显示' : '该内容已被隐藏屏蔽')
  } catch (err) {
    row.status = val === 1 ? 0 : 1
  }
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确认彻底删除该用户生成的共建内容吗？内容将被永久移除！', '严重警告', { type: 'warning' })
    .then(async () => {
      await deleteUgc(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    }).catch(() => {})
}

// 解析 JSON 格式图片数组，兼容容错
const parseImages = (jsonStr: string) => {
  if (!jsonStr) return []
  try {
    const arr = JSON.parse(jsonStr)
    return Array.isArray(arr) ? arr : []
  } catch (e) {
    return [jsonStr]
  }
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.ugc-manage-container { padding: 20px; }
</style>
