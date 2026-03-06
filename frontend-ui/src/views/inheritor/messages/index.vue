<template>
  <div class="app-container">
    <el-card>
      <div class="header-action">
        <h3>消息与咨询</h3>
      </div>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="demo-form-inline">
        <el-form-item label="咨询内容">
          <el-input v-model="queryParams.question" placeholder="模糊搜索" clearable />
        </el-form-item>
        <el-form-item label="回复状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width:120px">
            <el-option label="待回复" value="PENDING" />
            <el-option label="已回复" value="ANSWERED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table v-loading="loading" :data="msgList" border stripe>
         <el-table-column label="提问时间" prop="createTime" width="160" align="center" />
         <el-table-column label="提问用户" prop="username" width="120" show-overflow-tooltip />
         <el-table-column label="咨询内容" prop="question" min-width="250" show-overflow-tooltip />
         <el-table-column label="状态" prop="status" width="100" align="center">
           <template #default="scope">
             <el-tag :type="scope.row.status === 'ANSWERED' ? 'success' : 'warning'">
               {{ scope.row.status === 'ANSWERED' ? '已回复' : '待回复' }}
             </el-tag>
           </template>
         </el-table-column>
         <el-table-column label="操作" width="120" align="center">
           <template #default="scope">
             <el-button v-if="scope.row.status === 'PENDING'" link type="primary" @click="handleReply(scope.row)">进行回复</el-button>
             <el-button v-else link type="info" @click="handleView(scope.row)">查看详情</el-button>
           </template>
         </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-show="total > 0"
          :total="total"
          :current-page="queryParams.current"
          :page-size="queryParams.size"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>

    <!-- 回复弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <div class="q-box">
         <strong>提问内容：</strong>
         <p style="color:#666; margin-top:8px">{{ currentMsg.question }}</p>
      </div>
      <el-form style="margin-top:20px" v-if="!isViewOnly">
        <el-form-item label="回复内容">
          <el-input type="textarea" :rows="5" v-model="answerText" placeholder="请输入专业、详细的解答..." />
        </el-form-item>
      </el-form>
      <div v-else style="margin-top:20px; background:#f9f9f9; padding:15px; border-radius:4px">
         <strong>您的回复：</strong>
         <p style="color:#2ba245; margin-top:8px">{{ currentMsg.answer }}</p>
         <div style="font-size:12px;color:#999;text-align:right;margin-top:10px">{{ currentMsg.answerTime || currentMsg.updateTime }}</div>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ isViewOnly ? '关闭' : '取消' }}</el-button>
        <el-button v-if="!isViewOnly" type="primary" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
// @ts-ignore
import { getMyConsultations, replyConsultation } from '@/api/inheritor/consultation'

const loading = ref(false)
const msgList = ref([])
const total = ref(0)
const queryParams = ref({ current: 1, size: 10, question: undefined, status: undefined })

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isViewOnly = ref(false)
const currentMsg = ref<any>({})
const answerText = ref('')

const getList = async () => {
  loading.value = true
  try {
    const res: any = await getMyConsultations(queryParams.value)
    msgList.value = res.records
    total.value = res.total
  } catch (e) {} finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.value.current = 1; getList() }
const resetQuery = () => { queryParams.value.question = undefined; queryParams.value.status = undefined; handleQuery() }

const handleReply = (row: any) => {
  currentMsg.value = row
  answerText.value = ''
  isViewOnly.value = false
  dialogTitle.value = '回复咨询'
  dialogVisible.value = true
}

const handleView = (row: any) => {
  currentMsg.value = row
  isViewOnly.value = true
  dialogTitle.value = '查看内容'
  dialogVisible.value = true
}

const submitReply = async () => {
  if (!answerText.value.trim()) {
    return ElMessage.warning('请输入回复内容')
  }
  await replyConsultation(currentMsg.value.id, { answer: answerText.value })
  ElMessage.success('回复已发送')
  dialogVisible.value = false
  getList()
}

onMounted(() => getList())
</script>

<style scoped>
.header-action { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.header-action h3 { margin: 0; }
.pagination-container { margin-top: 20px; display: flex; justify-content: flex-end; }
.q-box { background: #f0f2f5; padding: 15px; border-radius: 4px; }
</style>
