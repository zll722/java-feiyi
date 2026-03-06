<template>
  <div class="clue-manage-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="线索名称">
          <el-input v-model="queryParams.name" placeholder="检索线索名称" clearable />
        </el-form-item>
        <el-form-item label="地区编码">
          <el-input v-model="queryParams.regionCode" placeholder="如：370100" clearable style="width: 140px"/>
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待处理" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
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
        <el-table-column label="上报人" width="160">
          <template #default="{ row }">
            <div>{{ row.reporterName }}</div>
            <div style="font-size: 12px; color: #999;">联系电话: <br/>{{ row.contactInfo || '未留信息' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="非遗线索名称" min-width="150" />
        <el-table-column label="线索描述" min-width="250">
          <template #default="{ row }">
            <div class="clue-desc">{{ row.description }}</div>
            <div class="clue-images" v-if="row.images">
               <el-image 
                 v-for="(img, idx) in parseImages(row.images)" 
                 :key="idx"
                 :src="img" 
                 :preview-src-list="parseImages(row.images)"
                 :initial-index="idx"
                 preview-teleported
                 style="width: 50px; height: 50px; margin-right: 5px; border-radius: 4px;"
                 fit="cover"
               />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="上报时间" width="160" align="center" />
        <el-table-column label="审核详情" min-width="150">
          <template #default="{ row }">
            <div v-if="row.status !== 'PENDING'" style="font-size: 13px;">
               <div><span style="color:#aaa;">时间:</span> {{ row.auditTime }}</div>
               <div><span style="color:#aaa;">备注:</span> {{ row.auditRemark || '无' }}</div>
            </div>
            <div v-else style="color:#bbb; font-style:italic;">等待审核中</div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <div v-if="row.status === 'PENDING'">
               <el-button size="small" type="success" link icon="Check" @click="handleAudit(row, 'APPROVED')">通过</el-button>
               <el-button size="small" type="warning" link icon="Close" @click="handleAudit(row, 'REJECTED')">驳回</el-button>
            </div>
            <div v-else>
               <el-button size="small" type="danger" link icon="Delete" @click="handleDelete(row)">删除</el-button>
            </div>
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

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditDialog.visible" :title="auditDialog.title" width="400px">
      <el-form :model="auditDialog">
        <el-form-item label="审批意见/备注：">
          <el-input v-model="auditDialog.remark" type="textarea" :rows="3" placeholder="填写给上报人的附加意见（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="auditDialog.visible = false">取消</el-button>
          <el-button type="primary" @click="submitAudit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getCluePage, auditClue, deleteClue } from '@/api/ichClue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = ref({
  current: 1,
  size: 10,
  name: '',
  regionCode: '',
  status: ''
})

const auditDialog = ref({
  visible: false,
  title: '',
  id: 0,
  status: '',
  remark: ''
})

const handleQuery = async () => {
  loading.value = true
  try {
    const params = { ...queryParams.value }
    const res: any = await getCluePage(params)
    // axios interceptor already unwraps res.data, so res IS the PageResult
    tableData.value = res.records || []
    total.value = res.total || 0
  } catch (e) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  queryParams.value = { current: 1, size: 10, name: '', regionCode: '', status: '' }
  handleQuery()
}

const handleAudit = (row: any, targetStatus: string) => {
  auditDialog.value.id = row.id
  auditDialog.value.status = targetStatus
  auditDialog.value.remark = ''
  auditDialog.value.title = targetStatus === 'APPROVED' ? `审核通过 - ${row.name}` : `驳回上报 - ${row.name}`
  auditDialog.value.visible = true
}

const submitAudit = async () => {
  try {
    await auditClue(auditDialog.value.id, auditDialog.value.status, auditDialog.value.remark)
    ElMessage.success('操作成功')
    auditDialog.value.visible = false
    handleQuery()
  } catch (err) {
  }
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确认删除该线索记录？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteClue(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    }).catch(() => {})
}

const getStatusType = (st: string) => {
  if (st === 'PENDING') return 'warning'
  if (st === 'APPROVED') return 'success'
  if (st === 'REJECTED') return 'danger'
  return 'info'
}

const getStatusLabel = (st: string) => {
  if (st === 'PENDING') return '待审核'
  if (st === 'APPROVED') return '已通过'
  if (st === 'REJECTED') return '已驳回'
  return st
}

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
.clue-manage-container { padding: 20px; }
.clue-desc { color: #333; margin-bottom: 5px; font-size: 13px; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden; }
.clue-images { display: flex; flex-wrap: wrap; }
</style>
