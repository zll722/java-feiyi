<template>
  <div class="my-profile-container" v-loading="loading">
    <el-card shadow="never" class="profile-card">
      <template #header>
        <div class="card-header">
          <span>我的传承人档案</span>
          <el-tag :type="getStatusType(form.applyStatus)" v-if="form.applyStatus">
            {{ getStatusText(form.applyStatus) }}
          </el-tag>
        </div>
      </template>

      <div class="alert-box" v-if="form.applyStatus === 'REJECTED'">
        <el-alert title="您的入驻请求被驳回，请修改后重新提交" :description="form.applyRemark" type="error" show-icon />
      </div>
      <div class="alert-box" v-else-if="!form.id">
        <el-alert title="请完善以下信息提交入驻申请" type="info" show-icon />
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="profile-form">
        <el-row :gutter="40">
          <el-col :span="12">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="form.realName" placeholder="请输入真实姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="40">
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择出生日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="传承级别" prop="level">
              <el-select v-model="form.level" placeholder="请选择传承级别" style="width: 100%">
                <el-option label="国家级" value="NATIONAL" />
                <el-option label="省级" value="PROVINCIAL" />
                <el-option label="市级" value="MUNICIPAL" />
                <el-option label="县级" value="COUNTY" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="40">
          <el-col :span="12">
            <el-form-item label="所属地区" prop="regionCode">
              <el-select v-model="form.regionCode" placeholder="请选择地区" style="width: 100%">
                <el-option label="济南市" value="370100" />
                <el-option label="青岛市" value="370200" />
                <el-option label="淄博市" value="370300" />
                <el-option label="潍坊市" value="370700" />
                <el-option label="济宁市" value="370800" />
                <el-option label="泰安市" value="370900" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="form.address" placeholder="请输入工作室或详细地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="技艺专长" prop="specialty">
          <el-input v-model="form.specialty" placeholder="一句话概括您的技艺专长" />
        </el-form-item>

        <el-form-item label="个人简介" prop="bio">
          <el-input v-model="form.bio" type="textarea" :rows="4" placeholder="请详细描述您的从艺经历" />
        </el-form-item>

        <el-form-item label="荣誉成就" prop="honor">
          <el-input v-model="form.honor" type="textarea" :rows="3" placeholder="请列举您获得的重要荣誉或奖项" />
        </el-form-item>

        <el-form-item label="资质证明" prop="certUrl">
          <el-upload
            class="cert-uploader"
            action="/api/media/upload?type=IMAGE"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <img v-if="form.certUrl" :src="form.certUrl" class="cert-img" />
            <el-icon v-else class="cert-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">请上传清晰的传承人证书或获奖证书扫描件 (JPG/PNG，不超过5MB)</div>
        </el-form-item>

        <el-form-item class="submit-action">
          <el-button type="primary" size="large" @click="submitProfile" :disabled="form.applyStatus === 'PENDING'">
            {{ form.id ? '保存修改' : '提交入驻申请' }}
          </el-button>
          <span class="info-text" v-if="form.applyStatus === 'PENDING'">档案正在审核中，无法修改</span>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const formRef = ref()

const form = reactive({
  id: null as any,
  realName: '',
  gender: 1,
  birthDate: '',
  regionCode: '',
  address: '',
  level: '',
  specialty: '',
  bio: '',
  honor: '',
  certUrl: '',
  applyStatus: '',
  applyRemark: ''
})

const rules = {
  realName: [{ required: true, message: '真实姓名不能为空', trigger: 'blur' }],
  level: [{ required: true, message: '请选择传承级别', trigger: 'change' }],
  regionCode: [{ required: true, message: '请选择所属地区', trigger: 'change' }],
  specialty: [{ required: true, message: '技艺专长不能为空', trigger: 'blur' }],
  bio: [{ required: true, message: '个人简介不能为空', trigger: 'blur' }]
}

const uploadHeaders = {
  Authorization: 'Bearer ' + localStorage.getItem('token')
}

const loadProfile = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/api/inheritor/profile/me')
    if (res && res.id) {
      Object.assign(form, res)
    }
  } catch(e) {
    // me 接口如果是403或404可能没有数据，忽略
  } finally { loading.value = false }
}

const beforeUpload = (file: any) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) ElMessage.error('上传图片只能是 JPG/PNG 格式!')
  if (!isLt5M) ElMessage.error('上传图片大小不能超过 5MB!')
  return isImage && isLt5M
}

const handleUploadSuccess = (res: any) => {
  if (res.code === 200) {
    form.certUrl = res.data.fileUrl || res.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

const submitProfile = () => {
  formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        if (form.id) {
          await request.put('/api/inheritor/profile', form)
          ElMessage.success('保存成功！')
        } else {
          await request.post('/api/inheritor/profile/apply', form)
          ElMessage.success('申请提交成功！请等待管理员审核。')
        }
        loadProfile()
      } catch(e) {} finally { loading.value = false }
    }
  })
}

const getStatusText = (status: string) => ({ PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回' }[status] || '未提交')
const getStatusType = (status: string): any => ({ PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }[status] || 'info')

onMounted(() => loadProfile())
</script>

<style lang="scss" scoped>
.my-profile-container {
  max-width: 1000px; margin: 0 auto;
}
.profile-card {
  border-radius: 8px;
  .card-header { display: flex; justify-content: space-between; align-items: center; font-size: 18px; font-weight: bold; }
}
.alert-box { margin-bottom: 20px; }
.profile-form {
  .submit-action { margin-top: 30px; border-top: 1px solid #eee; padding-top: 20px; .info-text { margin-left:15px; color:#999; font-size:13px; } }
}

.cert-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9; border-radius: 6px; cursor: pointer; position: relative; overflow: hidden;
    &:hover { border-color: #409EFF; }
  }
  .cert-uploader-icon { font-size: 28px; color: #8c939d; width: 178px; height: 178px; text-align: center; }
  .cert-img { width: 178px; height: 178px; display: block; object-fit: cover; }
}
.upload-tip { font-size: 12px; color: #999; line-height: 1.2; margin-top: 6px; }
</style>
