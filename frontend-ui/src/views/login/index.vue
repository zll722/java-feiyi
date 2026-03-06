<template>
  <div class="login-container">
    <el-card class="login-card">
      <div class="header">
        <h2 class="sys-title">齐鲁非遗馆</h2>
        <p class="sys-subtitle">管理系统登录</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" style="margin-top: 30px">
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入账号 (admin)" 
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码 (123456)" 
            size="large"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            class="submit-btn" 
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        const res: any = await request.post('/api/auth/login', form)
        // 存储 Token 和 用户信息
        localStorage.setItem('token', res.token)
        localStorage.setItem('user', JSON.stringify({
          userId: res.userId,
          role: res.role,
          nickname: res.nickname,
          avatar: res.avatar
        }))
        
        ElMessage.success('登录成功')
        
        // 跳转到重定向页面或首页
        const redirect = route.query.redirect as string || '/'
        router.push(redirect)
      } catch (err: any) {
        // 请求失败拦截器已处理错误提示
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.login-container {
  height: 100vh;
  width: 100vw;
  background: url('@/assets/vue.svg') no-repeat center center;
  background-color: $bg-color; // 宣纸白背景
  background-size: cover;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0; left: 0; right: 0; bottom: 0;
    background: rgba(249, 246, 240, 0.7); // 透出宣纸白的半透明遮罩
    backdrop-filter: blur(4px);
  }
}

.login-card {
  width: 420px;
  position: relative;
  z-index: 1;
  padding: 40px 30px;
  background: rgba(255, 255, 255, 0.95); // 微透明卡片
  
  .header {
    text-align: center;
    .sys-title {
      font-size: 28px;
      color: $primary-color; // 朱砂红
      margin: 0;
      letter-spacing: 2px;
    }
    .sys-subtitle {
      font-size: 14px;
      color: $text-secondary;
      margin-top: 10px;
      letter-spacing: 4px;
    }
  }

  .submit-btn {
    width: 100%;
    margin-top: 10px;
    font-size: 16px;
    letter-spacing: 4px;
  }
}
</style>
