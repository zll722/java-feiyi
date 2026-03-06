<template>
  <div class="category-manage-container">
    <el-row :gutter="24">
      <!-- 左侧：非遗分类配置 -->
      <el-col :span="14">
        <el-card shadow="never" class="dict-card">
          <template #header>
            <div class="card-header">
              <span class="title">山东非遗十大分类维护</span>
              <el-button type="primary" :icon="Plus" size="small" @click="openCategoryAdd">新增十大类</el-button>
            </div>
          </template>
          
          <el-table :data="categoryList" v-loading="ctgLoading" style="width: 100%" stripe>
            <el-table-column prop="id" label="分类ID" width="80" />
            <el-table-column prop="name" label="分类名称" />
            <el-table-column prop="sortOrder" label="排序权重" width="100" align="center" />
            <el-table-column label="操作" width="160" align="center">
              <template #default="{ row }">
                <el-button link type="primary" :icon="Edit" @click="openCategoryEdit(row)">编辑</el-button>
                <el-button link type="danger" :icon="Delete" @click="handleCategoryDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 右侧：山东省行政区划树预览 -->
      <el-col :span="10">
        <el-card shadow="never" class="dict-card">
          <template #header>
            <div class="card-header">
              <span class="title">山东省内行政区划（只读预览）</span>
              <el-tag type="info" size="small">数据已锁定</el-tag>
            </div>
          </template>
          
          <div class="tree-container" v-loading="regionLoading">
             <el-tree 
                :data="regionTree" 
                :props="{ children: 'children', label: 'label' }"
                accordion
                class="region-tree"
             >
                <template #default="{ node, data }">
                  <span class="custom-tree-node">
                    <span>{{ node.label }}</span>
                    <span class="tree-code">{{ data.value }}</span>
                  </span>
                </template>
             </el-tree>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 分类新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="400px" destroy-on-close>
      <el-form :model="form" ref="formRef" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="例如：传统美术" />
        </el-form-item>
        <el-form-item label="排序权重" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="1" :max="99" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCategory">确认保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

// ==== 非遗分类管理 ====
const ctgLoading = ref(false)
const categoryList = ref<any[]>([])

const fetchCategories = async () => {
   ctgLoading.value = true
   try {
     const res: any = await request.get('/api/portal/categories')
     categoryList.value = res || []
   } catch(e) {} finally { ctgLoading.value = false }
}

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = ref<any>({ id: undefined, name: '', sortOrder: 1 })
const rules = { name: [{ required: true, message: '分类名称不能为空', trigger: 'blur' }] }

const openCategoryAdd = () => {
  dialogTitle.value = '新增非遗分类'
  form.value = { id: undefined, name: '', sortOrder: 1 }
  dialogVisible.value = true
}

const openCategoryEdit = (row: any) => {
  dialogTitle.value = '编辑分类 - ' + row.name
  form.value = { ...row }
  dialogVisible.value = true
}

const submitCategory = () => {
   formRef.value.validate(async (valid: boolean) => {
     if (valid) {
        try {
          if (form.value.id) {
             await request.put(`/api/admin/categories/${form.value.id}`, form.value)
             ElMessage.success('修改成功')
          } else {
             await request.post('/api/admin/categories', form.value)
             ElMessage.success('添加成功')
          }
          dialogVisible.value = false
          fetchCategories()
        } catch(e) {}
     }
   })
}

const handleCategoryDelete = (row: any) => {
   ElMessageBox.confirm(`警告：确定删除【${row.name}】非遗分类吗？这可能导致关联项目无法显示分类名称。`, '严重警告', { type: 'error' }).then(async () => {
      await request.delete(`/api/admin/categories/${row.id}`)
      ElMessage.success('已强制删除')
      fetchCategories()
   }).catch(() => {})
}

// ==== 山东地区树只读预览 ====
const regionLoading = ref(false)
const regionTree = ref<any[]>([])

const fetchRegionTree = async () => {
   regionLoading.value = true
   try {
     const res: any = await request.get('/api/portal/regions/tree')
     regionTree.value = res || []
   } catch(e) {} finally { regionLoading.value = false }
}

onMounted(() => {
  fetchCategories()
  fetchRegionTree()
})
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.category-manage-container {
  height: 100%;
}

.dict-card {
  height: 100%;
  min-height: 600px;
  border-radius: $border-radius-large;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    .title {
      font-size: 16px;
      font-weight: 600;
      color: $primary-color;
      font-family: "Noto Serif SC", serif;
    }
  }
}

.tree-container {
  height: 500px;
  overflow-y: auto;
  padding: 10px;
  
  // 自定义滚动条风格
  &::-webkit-scrollbar {
    width: 6px;
  }
  &::-webkit-scrollbar-thumb {
    background: #EAE6D9;
    border-radius: 4px;
  }
}

.region-tree {
  background: transparent;
  
  .custom-tree-node {
    display: flex;
    justify-content: space-between;
    width: 100%;
    padding-right: 20px;
    align-items: center;
    font-size: 14px;
    
    .tree-code {
       color: #999;
       font-size: 12px;
    }
  }
}
</style>
