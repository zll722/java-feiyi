<template>
  <div class="consultation-manage-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="传承人档案ID">
          <el-input v-model="queryParams.inheritorId" placeholder="传承人ID" clearable />
        </el-form-item>
        <el-form-item label="咨询状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待回复 (PENDING)" value="PENDING" />
            <el-option label="已回复 (ANSWERED)" value="ANSWERED" />
            <el-option label="已关闭 (CLOSED)" value="CLOSED" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.question" placeholder="检索提问内容" clearable />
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
        <el-table-column label="提问用户" width="160">
          <template #default="{ row }">
            <div style="display: flex; align-items: center;">
              <el-avatar :size="28" :src="row.userAvatar" style="margin-right: 8px;" v-if="row.userAvatar" />
              <el-avatar :size="28" icon="UserFilled" style="margin-right: 8px;" v-else />
              <div style="line-height: 1.2;">
                 <span style="font-weight: bold;">{{ row.username }}</span><br/>
                 <span style="font-size: 12px; color: #999;">UID: {{ row.userId }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="受访对象 (传承人)" width="160">
          <template #default="{ row }">
            {{ row.inheritorName }} 
            <br />
            <el-tag size="small" type="info">ID: {{ row.inheritorId }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="问询内容" min-width="200">
          <template #default="{ row }">
            <div class="question-text"><strong>Q:</strong> {{ row.question }}</div>
            <div class="answer-text" v-if="row.answer">
               <strong>A:</strong> {{ row.answer }}
               <div style="font-size: 11px; color:#aaa; margin-top:2px;">{{ row.answerTime }} 回复</div>
            </div>
            <div class="answer-text unans" v-else> （尚未回复） </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提问时间" width="160" align="center" />
        <el-table-column label="监管操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <!-- 平台管理员主要负责违规清退，正常回复是由传承人在传承人端进行 -->
            <el-button size="small" type="danger" link icon="Delete" @click="handleDelete(row)">强删互动</el-button>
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
import { getConsultationPage, deleteConsultation } from '@/api/consultation'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const queryParams = ref({
  current: 1,
  size: 10,
  inheritorId: '',
  status: '',
  question: ''
})

const handleQuery = async () => {
  loading.value = true
  try {
    const params: any = { ...queryParams.value }
    if (params.status === '') Reflect.deleteProperty(params, 'status')
    if (params.type === '') Reflect.deleteProperty(params, 'type')
    if (!params.inheritorId) {
      Reflect.deleteProperty(params, 'inheritorId')
    }
    const res: any = await getConsultationPage(params)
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
  queryParams.value = { current: 1, size: 10, inheritorId: '', status: '', question: '' }
  handleQuery()
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('作为平台管理员强制删除该问答？此操作一般用于清理垃圾广告或违规言论！', '强制清理', { type: 'error' })
    .then(async () => {
      await deleteConsultation(row.id)
      ElMessage.success('已清理')
      handleQuery()
    }).catch(() => {})
}

const getStatusType = (st: string) => {
  if (st === 'PENDING') return 'warning'
  if (st === 'ANSWERED') return 'success'
  return 'info'
}

const getStatusLabel = (st: string) => {
  if (st === 'PENDING') return '待回复'
  if (st === 'ANSWERED') return '已回复'
  if (st === 'CLOSED') return '已关闭'
  return st
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.consultation-manage-container { padding: 20px; }
.question-text { color: #333; margin-bottom: 8px; }
.answer-text { background: #f8f9fa; padding: 8px; border-radius: 4px; color: #555; font-size: 13px; }
.unans { color: #bbb; font-style: italic; background: none; padding: 0;}
</style>
