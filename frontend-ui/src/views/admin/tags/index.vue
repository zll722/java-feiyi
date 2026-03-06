<template>
  <div class="tags-container">
    <el-card class="action-card" style="margin-bottom: 20px;">
      <el-button type="primary" @click="handleAdd" icon="Plus">新增标签</el-button>
    </el-card>

    <el-card>
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="标签名称" width="200" align="center">
          <template #default="{ row }">
            <el-tag :color="row.color || '#409EFF'" effect="dark" style="border: none;">
              {{ row.name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="color" label="颜色值" width="150" align="center" />
        <el-table-column prop="sortOrder" label="排序权重" width="120" align="center" />
        <el-table-column prop="createTime" label="创建时间" min-width="160" align="center" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" link icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="400px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="颜色" prop="color">
          <el-color-picker v-model="form.color" show-alpha />
          <span style="margin-left: 10px; color: #999;">默认为主题色</span>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :step="1" />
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
import { listAllTags, saveTag, updateTag, deleteTag } from '@/api/sysTag'

const loading = ref(false)
const tableData = ref<any[]>([])

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await listAllTags()
    // request.ts 拦截器已拆包，res 即为 data（数组）
    tableData.value = Array.isArray(res) ? res : []
  } catch (error) {
    ElMessage.error('获取标签列表失败')
  } finally {
    loading.value = false
  }
}

// =========== 弹窗逻辑 ===========
const dialogVisible = ref(false)
const dialogTitle = ref('新增标签')
const formRef = ref<FormInstance>()
const form = reactive({
  id: undefined,
  name: '',
  color: '#409EFF',
  sortOrder: 0
})

const rules = reactive<FormRules>({
  name: [{ required: true, message: '请输入标签名称', trigger: 'blur' }]
})

const handleAdd = () => {
  dialogTitle.value = '新增标签'
  form.id = undefined
  form.name = ''
  form.color = '#409EFF'
  form.sortOrder = 0
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '编辑标签'
  form.id = row.id
  form.name = row.name
  form.color = row.color || '#409EFF'
  form.sortOrder = row.sortOrder
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await updateTag(form.id, form)
        } else {
          await saveTag(form)
        }
        ElMessage.success(form.id ? '编辑成功' : '新增成功')
        dialogVisible.value = false
        loadData()
      } catch (error) {
        // request.ts 拦截器已弹出错误提示
      }
    }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确认要删除标签名称为 ${row.name} 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteTag(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (e) {}
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.tags-container {
  padding: 20px;
}
</style>
