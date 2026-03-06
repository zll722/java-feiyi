<template>
  <div class="announcement-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="标题">
          <el-input v-model="queryForm.title" placeholder="请输入公告标题" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="发布" :value="1" />
            <el-option label="草稿" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标受众">
          <el-select v-model="queryForm.targetRole" placeholder="请选择受众" clearable style="width: 150px">
            <el-option label="全部(ALL)" value="ALL" />
            <el-option label="管理员" value="ADMIN" />
            <el-option label="传承人" value="INHERITOR" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </el-form-item>
      </el-form>
      <div class="table-actions" style="margin-top: 10px;">
        <el-button type="success" @click="handleAdd" icon="Plus">发布公告</el-button>
      </div>
    </el-card>

    <el-card class="table-card" style="margin-top: 20px;">
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
           <template #default="{ row }">
             <el-tag size="small" type="danger" v-if="row.isTop" style="margin-right: 5px;">置顶</el-tag>
             {{ row.title }}
           </template>
        </el-table-column>
        <el-table-column prop="targetRole" label="受众" width="120" align="center">
          <template #default="{ row }">
             <el-tag v-if="row.targetRole === 'ALL'" type="success">全部</el-tag>
             <el-tag v-else type="info">{{ row.targetRole }}</el-tag>
          </template>
        </el-table-column>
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

      <div class="pagination-container" style="margin-top: 20px; display: flex; justify-content: flex-end;">
        <el-pagination
          v-model:current-page="queryForm.current"
          v-model:page-size="queryForm.size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="目标受众" prop="targetRole">
          <el-select v-model="form.targetRole" placeholder="请选择受众" style="width: 100%">
            <el-option label="全部(ALL)" value="ALL" />
            <el-option label="管理员" value="ADMIN" />
            <el-option label="传承人" value="INHERITOR" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item label="置顶" prop="isTop">
          <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">立即发布</el-radio>
            <el-radio :label="0">保存草稿</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入公告正文（支持富文本/Markdown等，暂作纯文本处理）" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getAnnouncementPage, saveAnnouncement, updateAnnouncement, deleteAnnouncement, updateAnnouncementStatus } from '@/api/sysAnnouncement'

const loading = ref(false)

const handleSelectionChange = (val: any) => {}
const tableData = ref<any[]>([])
const total = ref(0)
const queryForm = reactive({
  title: '',
  targetRole: '',
  status: undefined,
  current: 1,
  size: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await getAnnouncementPage(queryForm)
    tableData.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    ElMessage.error('网络错误')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryForm.current = 1
  loadData()
}
const handleCurrentChange = (val: number) => {
  queryForm.current = val
  loadData()
}

const handleStatusChange = async (row: any, val: number) => {
  try {
    await updateAnnouncementStatus(row.id, val)
    ElMessage.success('修改状态成功')
  } catch (err) {
    row.status = val === 1 ? 0 : 1
  }
}

const dialogVisible = ref(false)
const dialogTitle = ref('发布公告')
const formRef = ref<FormInstance>()
const form = reactive({
  id: undefined,
  title: '',
  content: '',
  targetRole: 'ALL',
  isTop: 0,
  status: 1
})
const rules = reactive<FormRules>({
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
})

const handleAdd = () => {
  dialogTitle.value = '发布公告'
  form.id = undefined
  form.title = ''
  form.content = ''
  form.targetRole = 'ALL'
  form.isTop = 0
  form.status = 1
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '修改公告'
  form.id = row.id
  form.title = row.title
  form.content = row.content
  form.targetRole = row.targetRole
  form.isTop = row.isTop
  form.status = row.status
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await updateAnnouncement(form.id, form)
        } else {
          await saveAnnouncement(form)
        }
        ElMessage.success('保存成功')
        dialogVisible.value = false
        loadData()
      } catch (err) {}
    }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确认删除公告：${row.title} 吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteAnnouncement(row.id)
      ElMessage.success('删除成功')
      loadData()
    }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.announcement-container { padding: 20px; }
</style>
