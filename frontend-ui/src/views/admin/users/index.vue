<template>
  <div class="users-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryForm" class="form-inline">
        <el-form-item label="用户名">
          <el-input v-model="queryForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="queryForm.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="queryForm.role" placeholder="请选择角色" clearable style="width: 150px">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="传承人" value="INHERITOR" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="table-actions">
        <el-button type="success" @click="handleAdd">新增用户</el-button>
      </div>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="150" />
        <el-table-column prop="avatar" label="头像" width="80" align="center">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatar" v-if="row.avatar" />
            <el-avatar :size="40" icon="UserFilled" v-else />
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.role === 'ADMIN'" type="danger">管理员</el-tag>
            <el-tag v-else-if="row.role === 'INHERITOR'" type="warning">传承人</el-tag>
            <el-tag v-else type="info">普通用户</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="150" />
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
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="warning" link @click="handleResetPwd(row)">重置密码</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryForm.current"
          v-model:page-size="queryForm.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!form.id">
          <el-input v-model="form.password" placeholder="不填写默认为123456" show-password />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="传承人" value="INHERITOR" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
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
import { 
  getUserPage, 
  saveUser, 
  updateUser, 
  deleteUser, 
  updateStatus, 
  resetPassword 
} from '@/api/sysUser'

// 查询表单数据
const queryForm = reactive({
  username: '',
  phone: '',
  role: '',
  status: undefined,
  current: 1,
  size: 10
})

const loading = ref(false)
const tableData = ref([])
const total = ref(0) // 总条数

// 获取分页数据
const loadData = async () => {
  loading.value = true
  try {
    const res: any = await getUserPage(queryForm)
    // request.ts 已拆包，res 即为 PageResult 对象
    tableData.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error(error)
    ElMessage.error('网络异常，获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryForm.current = 1
  loadData()
}

const resetQuery = () => {
  queryForm.username = ''
  queryForm.phone = ''
  queryForm.role = ''
  queryForm.status = undefined
  queryForm.current = 1
  loadData()
}

const handleSizeChange = (val: number) => {
  queryForm.size = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  queryForm.current = val
  loadData()
}

// 修改状态
const handleStatusChange = async (row: any, val: number) => {
  try {
    await updateStatus(row.id, val)
    ElMessage.success('修改状态成功')
  } catch (error) {
    row.status = val === 1 ? 0 : 1
    ElMessage.error('修改状态失败')
  }
}

// 重置密码
const handleResetPwd = (row: any) => {
  ElMessageBox.confirm(`确认要把用户 ${row.username} 的密码重置为 123456 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await resetPassword(row.id, '123456')
      ElMessage.success('重置密码成功')
    } catch (e) {}
  }).catch(() => {})
}

// 删除用户
const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确认要删除用户 ${row.username} 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteUser(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (e) {}
  }).catch(() => {})
}

// =========== 弹窗逻辑 ===========
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const formRef = ref<FormInstance>()
const form = reactive<any>({
  id: undefined,
  username: '',
  password: '',
  role: 'USER',
  nickname: '',
  phone: '',
  email: '',
  status: 1
})

const rules = reactive<FormRules>({
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
})

const handleAdd = () => {
  dialogTitle.value = '新增用户'
  form.id = undefined
  form.username = ''
  form.password = ''
  form.role = 'USER'
  form.nickname = ''
  form.phone = ''
  form.email = ''
  form.status = 1
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '修改用户'
  form.id = row.id
  form.username = row.username
  form.role = row.role
  form.nickname = row.nickname
  form.phone = row.phone
  form.email = row.email
  form.status = row.status
  form.password = '' // 不获取原密码
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await updateUser(form.id, form)
        } else {
          await saveUser(form)
        }
        ElMessage.success(form.id ? '修改成功' : '新增成功')
        dialogVisible.value = false
        loadData()
      } catch (error) {
        // request.ts 拦截器已弹出错误提示
      }
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.users-container {
  padding: 20px;
}
.search-card {
  margin-bottom: 20px;
}
.table-actions {
  margin-top: 10px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
