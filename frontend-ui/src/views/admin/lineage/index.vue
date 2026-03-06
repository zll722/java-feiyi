<template>
  <div class="lineage-container">
    <el-card class="action-card">
      <el-form :inline="true" class="form-inline">
        <el-form-item label="选择非遗项目">
          <el-select v-model="selectedProjectId" placeholder="请选择需要查看的非遗项目" filterable style="width: 300px" @change="loadLineageTree">
            <!-- 此时需要由父组件或全局状态提供项目列表数据，暂用 mock 演示 -->
            <el-option v-for="item in projectOptions" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :disabled="!selectedProjectId" @click="handleAddRelation">新增师徒关联</el-button>
          <el-button @click="loadLineageTree" :disabled="!selectedProjectId" icon="Refresh">刷新图谱</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="tree-card" v-loading="loading">
      <div v-if="!selectedProjectId" class="empty-tip">
        <el-empty description="请先选择左上角的非遗项目以查看其传承谱系" />
      </div>
      <div v-else-if="treeData.length === 0" class="empty-tip">
        <el-empty description="该项目暂无传承谱系数据，请点击上方按钮新增" />
      </div>
      <div v-else class="tree-wrapper">
        <!-- 简单实现树形控件展示，实际可使用 echarts 关系图或者 org-tree -->
        <el-tree
          :data="treeData"
          node-key="id"
          default-expand-all
          :expand-on-click-node="false"
        >
          <template #default="{ node, data }">
            <div class="custom-tree-node">
              <el-avatar :size="32" :src="data.avatar" v-if="data.avatar" />
              <el-avatar :size="32" icon="UserFilled" v-else />
              <div class="node-info">
                <span class="name">{{ data.name }}</span>
                <el-tag size="small" type="warning" v-if="data.level">{{ data.level }}</el-tag>
                <div class="relation-desc" v-if="data.relationInfo">
                  <el-tag size="small" type="info">{{ data.relationInfo.startYear || '未知年份' }} 拜师</el-tag>
                  <span class="desc-text">{{ data.relationInfo.relationDesc }}</span>
                </div>
              </div>
              <div class="node-actions">
                <el-button type="primary" link size="small" @click.stop="handleAddApprentice(data)">收徒</el-button>
                <el-button type="danger" link size="small" v-if="data.relationInfo" @click.stop="handleDeleteRelation(data.relationInfo.lineageId, data.name)">解除关系</el-button>
              </div>
            </div>
          </template>
        </el-tree>
      </div>
    </el-card>

    <!-- 新增师徒关系弹窗 -->
    <el-dialog title="配置师徒关系" v-model="dialogVisible" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="师傅传承人 ID" prop="masterId">
          <el-input-number v-model="form.masterId" :min="1" style="width: 100%" placeholder="请输入师傅的传承人档案 ID" />
        </el-form-item>
        <el-form-item label="徒弟传承人 ID" prop="apprenticeId">
          <el-input-number v-model="form.apprenticeId" :min="1" style="width: 100%" placeholder="请输入徒弟的传承人档案 ID" />
        </el-form-item>
        <el-form-item label="拜师年份" prop="startYear">
          <el-date-picker v-model="form.startYear" type="year" value-format="YYYY" placeholder="选择拜师年份" style="width: 100%" />
        </el-form-item>
        <el-form-item label="关系描述" prop="relationDesc">
          <el-input v-model="form.relationDesc" type="textarea" :rows="2" placeholder="如：正式收徒、学艺启蒙" />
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
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getProjectLineageTree, saveLineage, deleteLineage } from '@/api/lineage'

const loading = ref(false)
const selectedProjectId = ref<number | undefined>(undefined)
const treeData = ref<any[]>([])

// 模拟项目选项，后续应从项目API获取
const projectOptions = ref([
  { id: 1, name: '潍坊风筝' },
  { id: 2, name: '泰山皮影戏' }
])

const loadLineageTree = async () => {
  if (!selectedProjectId.value) return
  loading.value = true
  try {
    const res: any = await getProjectLineageTree(selectedProjectId.value)
    if (res.code === 200) {
      treeData.value = res.data
    } else {
      ElMessage.error(res.message || res.msg || '获取图谱失败')
    }
  } catch (error) {
    ElMessage.error('网络请求异常')
  } finally {
    loading.value = false
  }
}

// 弹窗表单逻辑
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({
  masterId: undefined as number | undefined,
  apprenticeId: undefined as number | undefined,
  projectId: undefined as number | undefined,
  startYear: '',
  relationDesc: ''
})

const rules = reactive<FormRules>({
  masterId: [{ required: true, message: '请输入师傅ID', trigger: 'blur' }],
  apprenticeId: [{ required: true, message: '请输入徒弟ID', trigger: 'blur' }]
})

const handleAddRelation = () => {
  form.masterId = undefined
  form.apprenticeId = undefined
  form.projectId = selectedProjectId.value
  form.startYear = ''
  form.relationDesc = ''
  dialogVisible.value = true
}

// 快捷收徒
const handleAddApprentice = (masterData: any) => {
  form.masterId = masterData.id
  form.apprenticeId = undefined
  form.projectId = selectedProjectId.value
  form.startYear = ''
  form.relationDesc = ''
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (valid) {
      if (form.masterId === form.apprenticeId) {
        ElMessage.warning('师傅和徒弟不能是同一个人')
        return
      }
      try {
        const payload = { ...form }
        if (payload.startYear) {
          payload.startYear = parseInt(payload.startYear) as any
        } else {
          payload.startYear = undefined as any
        }
        
        const res: any = await saveLineage(payload)
        if (res.code === 200) {
          ElMessage.success('配置关系成功')
          dialogVisible.value = false
          loadLineageTree()
        } else {
          ElMessage.error(res.message || res.msg || '操作失败')
        }
      } catch (error) {
        ElMessage.error('请求失败')
      }
    }
  })
}

const handleDeleteRelation = (lineageId: number, name: string) => {
  ElMessageBox.confirm(`确认要解除与【${name}】的师徒关联吗？该操作不会删除传承人档案本身。`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res: any = await deleteLineage(lineageId)
      if (res.code === 200) {
        ElMessage.success('解除成功')
        loadLineageTree()
      } else {
        ElMessage.error(res.message || res.msg || '解除失败')
      }
    } catch (e) {}
  }).catch(() => {})
}
</script>

<style scoped lang="scss">
.lineage-container {
  padding: 20px;
}
.action-card {
  margin-bottom: 20px;
}
.tree-card {
  min-height: 500px;
}
.empty-tip {
  padding: 100px 0;
}
.tree-wrapper {
  padding: 20px;
}

.custom-tree-node {
  display: flex;
  align-items: center;
  flex: 1;
  padding: 8px 0;
  
  .node-info {
    margin-left: 12px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    
    .name {
      font-weight: bold;
      font-size: 15px;
      margin-right: 8px;
    }
    .relation-desc {
      margin-top: 4px;
      font-size: 12px;
      color: #777;
      display: flex;
      align-items: center;
      .desc-text {
        margin-left: 6px;
      }
    }
  }
  
  .node-actions {
    margin-left: auto;
    margin-right: 20px;
    opacity: 0;
    transition: opacity 0.2s;
  }
  
  &:hover .node-actions {
    opacity: 1;
  }
}

:deep(.el-tree-node__content) {
  height: auto;
  border-bottom: 1px dashed #eee;
}
</style>
