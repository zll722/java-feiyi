<template>
  <div class="auth-container">
    <el-card class="auth-card">
      <div class="brand">
        <h2 class="title">齐鲁非遗馆</h2>
        <p class="subtitle">让非遗活在当下</p>
      </div>

      <el-tabs v-model="activeTab" class="auth-tabs" stretch>
        <!-- 登录 Tab -->
        <el-tab-pane label="登 录" name="login">
          <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" @keyup.enter="handleLogin">
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入账号" size="large" :prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" size="large" :prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleLogin">
                立即登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 注册 Tab -->
        <el-tab-pane label="注 册" name="register">
          <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules">
            <el-form-item prop="username">
              <el-input v-model="registerForm.username" placeholder="设置账号（4~20位字符）" size="large" :prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="设置密码（6~20位）" size="large" :prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" size="large" :prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="role">
              <el-radio-group v-model="registerForm.role">
                <el-radio label="USER" border>普通访客</el-radio>
                <el-radio label="INHERITOR" border>我是传承人</el-radio>
              </el-radio-group>
            </el-form-item>
            <div class="form-tip" v-show="registerForm.role === 'INHERITOR'">
              * 传承人注册后需在工作台完善资料，经管理员审核通过后方可获得专属权益。
            </div>
            <el-form-item>
              <el-button type="success" size="large" class="submit-btn" :loading="loading" @click="handleRegister">
                立即注册
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <div class="back-home">
      <el-button link type="info" @click="router.push('/portal/home')">
        <el-icon><Back /></el-icon> 暂不登录，先去逛逛
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { User, Lock, Back } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const activeTab = ref('login')
const loading = ref(false)

// 登录相关
const loginFormRef = ref()
const loginForm = reactive({ username: '', password: '' })
const loginRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 注册相关
const registerFormRef = ref()
const registerForm = reactive({ username: '', password: '', confirmPassword: '', role: 'USER' })

const validatePass2 = (_rule: any, value: string, callback: any) => {
  if (value === '') callback(new Error('请再次输入密码'))
  else if (value !== registerForm.password) callback(new Error('两次输入密码不一致'))
  else callback()
}

const registerRules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 4, max: 20, message: '长度为 4 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度为 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validatePass2, trigger: 'blur' }],
  role: [{ required: true, message: '请选择注册角色', trigger: 'change' }]
}

const handleLogin = () => {
  loginFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        const res: any = await request.post('/api/auth/login', loginForm)
        localStorage.setItem('token', res.token)
        localStorage.setItem('user', JSON.stringify({
          userId: res.userId, role: res.role, nickname: res.nickname, avatar: res.avatar, username: res.username
        }))
        ElMessage.success('登录成功')

        const redirect = route.query.redirect as string
        if (redirect) router.push(redirect)
        else {
          if (res.role === 'ADMIN') router.push('/admin/dashboard')
          else if (res.role === 'INHERITOR') router.push('/inheritor/dashboard')
          else router.push('/portal/home')
        }
      } catch (err) {} finally { loading.value = false }
    }
  })
}

const handleRegister = () => {
  registerFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        await request.post('/api/auth/register', {
          username: registerForm.username,
          password: registerForm.password,
          role: registerForm.role
        })
        if (registerForm.role === 'INHERITOR') {
          ElMessage.success('传承人账号注册成功！请等待管理员审核，审核通过后即可登录。')
          // 传承人账号需审核，不自动跳转登录
          activeTab.value = 'login'
        } else {
          ElMessage.success('注册成功！请使用新账号登录')
          activeTab.value = 'login'
          loginForm.username = registerForm.username
          loginForm.password = registerForm.password
        }
      } catch (err) {} finally { loading.value = false }
    }
  })
}
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.auth-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: $bg-color;
  position: relative;

  &::before {
    content: ''; position: absolute; top: 0; left: 0; right: 0; bottom: 0;
    background: linear-gradient(135deg, rgba(139,26,26,0.08) 0%, rgba(249,246,240,0.9) 100%);
    backdrop-filter: blur(2px);
  }
}

.auth-card {
  width: 440px;
  position: relative;
  z-index: 10;
  padding: 30px 20px;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.12);

  .brand {
    text-align: center;
    margin-bottom: 25px;
    .title { color: $primary-color; font-size: 26px; font-weight: bold; margin: 0; letter-spacing: 2px; }
    .subtitle { color: $text-secondary; font-size: 14px; margin-top: 8px; letter-spacing: 4px; }
  }

  .auth-tabs {
    :deep(.el-tabs__item) { font-size: 16px; font-weight: 500; }
  }

  .submit-btn { width: 100%; font-size: 16px; letter-spacing: 4px; margin-top: 10px; }

  .form-tip {
    font-size: 12px;
    color: #e6a23c;
    line-height: 1.5;
    margin-bottom: 16px;
    background: #fdf6ec;
    padding: 8px 12px;
    border-radius: 4px;
  }
}

.back-home {
  position: relative;
  z-index: 10;
  margin-top: 20px;
}
</style>
