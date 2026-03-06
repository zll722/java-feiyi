<template>
  <div class="inheritor-manage-container">
    <!-- 顶部检索区 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams" class="demo-form-inline">
        <el-form-item label="传承人姓名">
          <el-input v-model="queryParams.realName" placeholder="输入姓名检索" clearable />
        </el-form-item>
        
        <el-form-item label="入驻状态">
          <el-select v-model="queryParams.applyStatus" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
        </el-form-item>

        <el-form-item label="传承级别">
             <el-select v-model="queryParams.level" placeholder="全部" clearable style="width: 140px">
               <el-option label="国家级" value="NATIONAL" />
               <el-option label="省级" value="PROVINCIAL" />
               <el-option label="市级" value="MUNICIPAL" />
               <el-option label="县级" value="COUNTY" />
             </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
          <el-button type="success" :icon="Plus" @click="openAddDrawer">代建档案</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 传承人列表 -->
    <el-card class="table-card">
      <el-table :data="inheritorList" v-loading="loading" style="width: 100%" stripe>
        <el-table-column label="头像" width="80" align="center">
          <template #default="{ row }">
             <el-avatar :size="40" :src="row.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
          </template>
        </el-table-column>
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column prop="gender" label="性别" width="80" align="center">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : row.gender === 0 ? '女' : '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="level" label="传承级别" width="100" align="center">
           <template #default="{ row }">
              <el-tag :type="getLevelType(row.level)" size="small">{{ getLevelText(row.level) }}</el-tag>
           </template>
        </el-table-column>
        <el-table-column prop="specialty" label="技艺特长" min-width="180" show-overflow-tooltip />
        <el-table-column prop="regionName" label="所在地区" width="150" />
        <el-table-column prop="applyStatus" label="入驻审核" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.applyStatus)">{{ getStatusText(row.applyStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="关联项目" min-width="180">
          <template #default="{ row }">
             <div v-if="row.projects && row.projects.length > 0">
               <el-tag v-for="p in row.projects" :key="p.projectId" size="small" type="info" style="margin:2px">
                 {{ p.projectName }}
               </el-tag>
             </div>
             <span v-else style="color:#999">暂无绑定</span>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="{ row }">
             <!-- <el-button link type="primary" :icon="View" @click="handleView(row)">详情</el-button> -->
             <el-button link type="primary" :icon="Edit" @click="openEditDrawer(row)">编辑档案</el-button>
             <el-button link type="success" :icon="Select" v-if="row.applyStatus === 'PENDING'" @click="openAuditDialog(row)">入驻审核</el-button>
             <el-button link type="warning" :icon="Share" @click="openLineageDrawer(row)">添加师徒</el-button>
             <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>

    <!-- 传承人信息编辑侧边抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      :title="dialogTitle"
      size="650px"
      :destroy-on-close="true"
    >
      <div class="drawer-content">
        <el-form :model="form" ref="formRef" :rules="rules" label-width="100px" label-position="top">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="真实姓名" prop="realName">
                <el-input v-model="form.realName" placeholder="如：张三" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="性别" prop="gender">
                <el-radio-group v-model="form.gender">
                  <el-radio :label="1">男</el-radio>
                  <el-radio :label="0">女</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
             <el-col :span="12">
               <el-form-item label="出生日期" prop="birthDate">
                 <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" placeholder="选择日期" />
               </el-form-item>
             </el-col>
             <el-col :span="12">
               <el-form-item label="传承级别" prop="level">
                 <el-select v-model="form.level" placeholder="请选择级别" style="width: 100%">
                   <el-option label="国家级" value="NATIONAL" />
                   <el-option label="省级" value="PROVINCIAL" />
                   <el-option label="市级" value="MUNICIPAL" />
                   <el-option label="县级" value="COUNTY" />
                 </el-select>
               </el-form-item>
             </el-col>
          </el-row>

           <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="地区编码" prop="regionCode">
                <el-input v-model="form.regionCode" placeholder="如：370102" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="技艺特长" prop="specialty">
                <el-input v-model="form.specialty" placeholder="如：木雕技法、古琴斫制" />
              </el-form-item>
            </el-col>
           </el-row>

          <el-form-item label="详细从艺简介" prop="bio">
            <el-input v-model="form.bio" type="textarea" :rows="4" placeholder="填写其从艺经历及历史渊源..." />
          </el-form-item>
          
          <el-form-item label="荣誉与成就" prop="honor">
            <el-input v-model="form.honor" type="textarea" :rows="3" placeholder="填写获得的奖项、称号..." />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div style="flex: auto">
          <el-button @click="drawerVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">保存档案</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 绑定师徒关系抽屉 -->
    <el-drawer
      v-model="lineageDrawerVisible"
      :title="lineageDialogTitle"
      size="500px"
      :destroy-on-close="true"
    >
      <div class="drawer-content">
        <el-alert title="提示：填写的徒弟 ID 将与当前传承人建立「师徒传承」关系，并绑定至指定非遗项目。" type="info" show-icon style="margin-bottom:20px"/>
        <el-form :model="lineageForm" ref="lineageFormRef" :rules="lineageRules" label-width="120px" label-position="left">
          <el-form-item label="非遗项目 ID" prop="projectId">
             <el-input-number v-model="lineageForm.projectId" :min="1" style="width:100%" placeholder="填写关联的非遗项目ID" />
          </el-form-item>
          <el-form-item label="徒弟档案 ID" prop="apprenticeId">
             <el-input-number v-model="lineageForm.apprenticeId" :min="1" style="width:100%" placeholder="被绑定为徒弟的传承人档案ID" />
          </el-form-item>
          <el-form-item label="拜师年份" prop="startYear">
             <el-date-picker v-model="lineageForm.startYear" type="year" value-format="YYYY" style="width:100%" placeholder="选择拜师年份"/>
          </el-form-item>
          <el-form-item label="关系说明" prop="relationDesc">
             <el-input v-model="lineageForm.relationDesc" placeholder="如：第八代传人 / 关门弟子" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div style="flex: auto">
          <el-button @click="lineageDrawerVisible = false">取消</el-button>
          <el-button type="warning" @click="submitLineage">建立谱系关系</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Search, Refresh, Plus, Edit, Select, Delete, Share } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

// ==== 数据列表 ====
const loading = ref(false)
const inheritorList = ref<any[]>([])
const total = ref(0)
const queryParams = ref({
  current: 1,
  size: 10,
  realName: '',
  applyStatus: '',
  level: ''
})

onMounted(() => {
  getList()
})

const getList = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/api/admin/inheritors', { params: queryParams.value })
    inheritorList.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.value.current = 1; getList() }
const resetQuery = () => { queryParams.value = { current: 1, size: 10, realName: '', applyStatus: '', level: '' }; getList() }

// ==== 档案表单 Drawer ====
const drawerVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = ref<any>({
  id: undefined, realName: '', gender: 1, birthDate: '', level: '', 
  regionCode: '', specialty: '', bio: '', honor: ''
})

const rules = {
  realName: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  level: [{ required: true, message: '请选择传承级别', trigger: 'change' }]
}

const openAddDrawer = () => {
  dialogTitle.value = '代建传承人档案 (新增)'
  form.value = { id: undefined, realName: '', gender: 1, birthDate: '', level: '', regionCode: '', specialty: '', bio: '', honor: '' }
  drawerVisible.value = true
}

const openEditDrawer = (row: any) => {
  dialogTitle.value = '编辑档案 - ' + row.realName
  form.value = { ...row }
  drawerVisible.value = true
}

const submitForm = () => {
  formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        if (form.value.id) {
          await request.put(`/api/admin/inheritors/${form.value.id}`, form.value)
          ElMessage.success('修改成功')
        } else {
          await request.post('/api/admin/inheritors', form.value)
          ElMessage.success('代建档案成功')
        }
        drawerVisible.value = false
        getList()
      } catch (err) {}
    }
  })
}

// ==== 删除 ====
const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除传承人 [${row.realName}] 的档案吗？`, '警告', { type: 'error' }).then(async () => {
    await request.delete(`/api/admin/inheritors/${row.id}`)
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

// ==== 审核入驻 ====
const openAuditDialog = (row: any) => {
  ElMessageBox.confirm(`您正在审核 [${row.realName}] 的入驻申请，请选择通过还是驳回？`, '资质审核', {
    confirmButtonText: '审核通过',
    cancelButtonText: '残忍驳回',
    type: 'warning',
    distinguishCancelAndClose: true
  }).then(async () => {
    await request.post(`/api/admin/inheritors/${row.id}/audit`, { auditStatus: 'APPROVED' })
    ElMessage.success('审核通过')
    getList()
  }).catch(async (action) => {
    if (action === 'cancel') {
        await request.post(`/api/admin/inheritors/${row.id}/audit`, { auditStatus: 'REJECTED', remark: '管理员后台操作：驳回入驻' })
        ElMessage.warning('已被驳回')
        getList()
    }
  })
}

// ==== 绑定师徒关系 Drawer ====
const lineageDrawerVisible = ref(false)
const lineageDialogTitle = ref('')
const lineageFormRef = ref()
const lineageForm = ref<any>({
  masterId: undefined, apprenticeId: undefined, projectId: undefined, startYear: '', relationDesc: ''
})

const lineageRules = {
  projectId: [{ required: true, message: '非遗项目ID不能为空', trigger: 'blur' }],
  apprenticeId: [{ required: true, message: '徒弟档案ID不能为空', trigger: 'blur' }]
}

const openLineageDrawer = (row: any) => {
   lineageDialogTitle.value = `为 ${row.realName} 添加徒弟谱系`
   lineageForm.value = { masterId: row.id, apprenticeId: undefined, projectId: undefined, startYear: '', relationDesc: '' }
   if(row.projects && row.projects.length > 0){
      // 默认填入第一个关联的非遗项目
      lineageForm.value.projectId = row.projects[0].projectId
   }
   lineageDrawerVisible.value = true
}

const submitLineage = () => {
   lineageFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        await request.post('/api/admin/lineage', lineageForm.value)
        ElMessage.success('师徒谱系关系绑定成功')
        lineageDrawerVisible.value = false
      } catch(e) {}
    }
   })
}

// ==== UI 渲染 ====
const getLevelType = (level: string) => {
  const map: Record<string, string> = { NATIONAL: 'danger', PROVINCIAL: 'success', MUNICIPAL: 'warning', COUNTY: 'info' }
  return map[level] || 'info'
}
const getLevelText = (level: string) => {
  const map: Record<string, string> = { NATIONAL: '国家级', PROVINCIAL: '省级', MUNICIPAL: '市级', COUNTY: '县级' }
  return map[level] || '未知级别'
}

const getStatusType = (status: string) => {
  const map: Record<string, string> = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}
const getStatusText = (status: string) => {
  const map: Record<string, string> = { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回' }
  return map[status] || '未知'
}
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.inheritor-manage-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.filter-card {
  padding: 10px 0 0;
  :deep(.el-form-item) { margin-bottom: 16px; }
}
.table-card { flex: 1; }
.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 15px 0 0;
}
:deep(.el-drawer__header) {
  margin-bottom: 0;
  padding: 20px;
  border-bottom: 1px solid $border-color-light;
  font-family: "Noto Serif SC", serif;
  font-weight: 600;
  color: $primary-color;
}
</style>
