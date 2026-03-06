<template>
  <div class="user-enrollments">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <span>活动报名记录</span>
        </div>
      </template>

      <div class="enrollment-list" v-loading="loading">
        <el-empty v-if="!loading && list.length === 0" description="暂无活动报名记录" />
        
        <el-row :gutter="20" v-else>
          <el-col :span="12" v-for="item in list" :key="item.id">
            <el-card class="enrollment-card" shadow="hover">
              <div class="card-header">
                <span class="activity-title" @click="goToActivity(item.activityId)">
                  <el-icon><Calendar /></el-icon> {{ item.activityTitle || `活动ID: ${item.activityId}` }}
                </span>
                <el-tag :type="getStatusType(item.status)">{{ getStatusText(item.status) }}</el-tag>
              </div>
              
              <div class="card-body">
                <div class="info-item">
                  <span class="label">报名信息：</span>
                  <span class="value">{{ item.realName }} / {{ item.phone }}</span>
                </div>
                <div class="info-item">
                  <span class="label">报名时间：</span>
                  <span class="value">{{ item.createTime }}</span>
                </div>
                <div class="info-item" v-if="item.checkedIn">
                  <span class="label">签到状态：</span>
                  <span class="value success-text"><el-icon><Check /></el-icon> 已签到（{{ item.checkInTime }}）</span>
                </div>
                <div class="info-item" v-else>
                  <span class="label">签到状态：</span>
                  <span class="value warning-text">未签到</span>
                </div>
                <!-- 电子凭证 -->
                <div class="qr-code-box" v-if="item.status === 'APPROVED' && item.qrCode">
                  <el-button type="primary" plain size="small" @click="showQrCode(item)">
                    <el-icon><Ticket /></el-icon> 查看电子凭证
                  </el-button>
                </div>
              </div>
              
              <div class="card-footer">
                <el-button 
                  v-if="item.status === 'PENDING' || item.status === 'APPROVED'" 
                  type="danger" 
                  link 
                  @click="handleCancel(item)">
                  取消报名
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <!-- 二维码弹窗 -->
    <el-dialog v-model="qrVisible" title="活动入场电子凭证" width="300px" center>
      <div class="qr-dialog-content">
        <img :src="`https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=${encodeURIComponent(currentQrCode)}`" alt="QR Code" width="200" height="200" />
        <div class="qr-tip">请在活动现场向工作人员出示此二维码核销入场</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Check, Ticket } from '@element-plus/icons-vue'
import { getMyEnrollments, cancelEnrollment } from '@/api/user/enrollment'

const router = useRouter()
const loading = ref(false)
const list = ref<any[]>([])

const qrVisible = ref(false)
const currentQrCode = ref('')

const getList = async () => {
  loading.value = true
  try {
    const res: any = await getMyEnrollments()
    list.value = res || []
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const handleCancel = (item: any) => {
  ElMessageBox.confirm('确定要取消报名吗？取消后无法恢复', '提示', { type: 'warning' }).then(async () => {
    await cancelEnrollment(item.id)
    ElMessage.success('已取消报名')
    getList()
  }).catch(() => {})
}

const goToActivity = (id: number) => {
  router.push(`/portal/activities/${id}`)
}

const showQrCode = (item: any) => {
  currentQrCode.value = item.qrCode
  qrVisible.value = true
}

const getStatusText = (status: string) => {
  return { PENDING: '待审核', APPROVED: '报名成功', REJECTED: '已拒绝', CANCELLED: '已取消' }[status] || status
}
const getStatusType = (status: string): any => {
  return { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', CANCELLED: 'info' }[status] || 'info'
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.user-enrollments {
  .header { font-size: 16px; font-weight: bold; }
  .enrollment-list {
    margin-top: 15px;
    min-height: 300px;
  }
  
  .enrollment-card {
    margin-bottom: 20px;
    .card-header {
      display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #f0f0f0; padding-bottom: 10px; margin-bottom: 10px;
      .activity-title { font-weight: bold; font-size: 15px; cursor: pointer; display: flex; align-items: center; gap: 5px; &:hover { color: #409EFF; } }
    }
    .card-body {
      .info-item {
        font-size: 13px; line-height: 1.8;
        .label { color: #999; width: 70px; display: inline-block; }
        .value { color: #333; font-weight: 500; }
        .success-text { color: #67C23A; }
        .warning-text { color: #E6A23C; }
      }
      .qr-code-box { margin-top: 15px; border-top: 1px dashed #eee; padding-top: 15px; }
    }
    .card-footer {
      margin-top: 10px; text-align: right;
    }
  }

  .qr-dialog-content {
    display: flex; flex-direction: column; align-items: center; justify-content: center;
    .qr-tip { margin-top: 15px; font-size: 12px; color: #666; text-align: center; }
  }
}
</style>
