<template>
  <div class="comments-manage-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="评论对象类型">
          <el-select v-model="queryParams.targetType" placeholder="全部" clearable style="width: 140px">
            <el-option label="非遗项目" value="PROJECT" />
            <el-option label="传承日志" value="LOG" />
            <el-option label="项目作品" value="ARTWORK" />
            <el-option label="传承人动态" value="POST" />
          </el-select>
        </el-form-item>
        <el-form-item label="对象ID">
          <el-input v-model="queryParams.targetId" placeholder="关联对象的主键ID" clearable />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.content" placeholder="检索评论内容" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="正常显示" :value="1" />
            <el-option label="已屏蔽" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" style="margin-top: 20px;">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="评论ID" width="100" align="center" />
        <el-table-column label="评论人" width="180">
          <template #default="{ row }">
            <div style="display: flex; align-items: center;">
              <el-avatar :size="30" :src="row.userAvatar" style="margin-right: 10px;" v-if="row.userAvatar" />
              <el-avatar :size="30" icon="UserFilled" style="margin-right: 10px;" v-else />
              <span>{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="关联对象" width="160">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.targetType }}</el-tag>
            <span style="margin-left: 8px; font-size: 13px; color: #666;">ID: {{ row.targetId }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评论内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="score" label="评分" width="120" align="center">
          <template #default="{ row }">
            <el-rate v-if="row.score" v-model="row.score" disabled show-score text-color="#ff9900" />
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="正常"
              inactive-text="屏蔽"
              inline-prompt
              @change="(val: any) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评论时间" width="160" align="center" />
        <el-table-column label="操作" width="120" align="center" fixed="right">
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
import { getCommentPage, updateCommentStatus, deleteComment } from '@/api/ucComment'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const queryParams = ref({
  current: 1,
  size: 10,
  targetType: '',
  targetId: '',
  content: '',
  status: undefined
})

const handleQuery = async () => {
  loading.value = true
  try {
    const params: any = { ...queryParams.value }
    if (params.content === '') Reflect.deleteProperty(params, 'content')
    if (params.targetType === '') Reflect.deleteProperty(params, 'targetType')
    if (!params.targetId) Reflect.deleteProperty(params, 'targetId')

    const res: any = await getCommentPage(params)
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
  queryParams.value = { current: 1, size: 10, targetType: '', targetId: '', content: '', status: undefined }
  handleQuery()
}

const selectedIds = ref<number[]>([])
const handleSelectionChange = (val: any[]) => {
  selectedIds.value = val.map(item => item.id)
}

const handleStatusChange = async (row: any, val: any) => {
  try {
    await updateCommentStatus(row.id, val)
    ElMessage.success(val === 1 ? '已取消屏蔽' : '屏蔽成功')
  } catch (err) {
    row.status = val === 1 ? 0 : 1
  }
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确认删除该评论吗？此操作不可恢复！', '警告', { type: 'warning' })
    .then(async () => {
      await deleteComment(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    }).catch(() => {})
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.comments-manage-container {
  padding: 20px;
}
</style>
