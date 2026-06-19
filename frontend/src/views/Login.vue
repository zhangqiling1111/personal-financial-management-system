<template>
  <div class="login-container">
    <el-card class="login-card">
      <h2>个人理财系统</h2>
      <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading" style="width: 100%">登录</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="text" @click="showRegister = true">还没有账号？立即注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-dialog v-model="showRegister" title="注册" width="400px">
      <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password" type="password" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="registerForm.realName" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="registerForm.email" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="registerForm.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRegister = false">取消</el-button>
        <el-button type="primary" @click="handleRegister">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api/user'

const router = useRouter()
const formRef = ref()
const registerFormRef = ref()
const loading = ref(false)
const showRegister = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}

const handleLogin = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await login(form.username, form.password)
        console.log('登录响应:', res)
        console.log('响应类型:', typeof res)
        console.log('响应的所有键:', Object.keys(res || {}))
        
        // 保存token
        if (res.token) {
          localStorage.setItem('token', res.token)
          console.log('✓ 已保存token')
        }
        
        // 保存用户信息（userId）
        // 根据后端返回的数据结构调整
        let userIdSaved = false
        if (res.userId) {
          localStorage.setItem('userId', res.userId)
          console.log('✓ 已保存userId (格式1):', res.userId)
          userIdSaved = true
        } else if (res.user?.id) {
          localStorage.setItem('userId', res.user.id)
          console.log('✓ 已保存userId (格式2):', res.user.id)
          userIdSaved = true
        } else if (res.data?.userId) {
          localStorage.setItem('userId', res.data.userId)
          console.log('✓ 已保存userId (格式3):', res.data.userId)
          userIdSaved = true
        } else if (res.data?.user?.id) {
          localStorage.setItem('userId', res.data.user.id)
          console.log('✓ 已保存userId (格式4):', res.data.user.id)
          userIdSaved = true
        } else {
          console.warn('✗ 未找到userId字段，响应数据:', res)
        }
        
        // 保存用户名
        if (res.username) {
          localStorage.setItem('username', res.username)
          console.log('✓ 已保存username')
        } else if (res.user?.username) {
          localStorage.setItem('username', res.user.username)
          console.log('✓ 已保存username (从user对象)')
        }
        
        // 验证保存
        console.log('=== 验证localStorage ===')
        console.log('token:', localStorage.getItem('token') ? '✓' : '✗')
        console.log('userId:', localStorage.getItem('userId') ? '✓' : '✗')
        console.log('username:', localStorage.getItem('username') ? '✓' : '✗')
        
        ElMessage.success('登录成功')
        router.push('/dashboard')
      } catch (error) {
        // 详细记录错误信息
        console.error('Login error:', error)
        console.error('Error response:', error.response)
        console.error('Error response data:', error.response?.data)
        
        // 显示后端返回的具体错误信息
        if (error.response?.data) {
          const errorMsg = typeof error.response.data === 'string' 
            ? error.response.data 
            : error.response.data.message || JSON.stringify(error.response.data)
          console.error('Backend error message:', errorMsg)
          // 错误信息已经在拦截器中显示，这里不再重复显示
        } else if (!error.response) {
          ElMessage.error(error.message || '登录失败，请检查后端服务是否启动')
        }
      } finally {
        loading.value = false
      }
    }
  })
}

const handleRegister = async () => {
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await register(registerForm)
        ElMessage.success('注册成功，请登录')
        showRegister.value = false
      } catch (error) {
        ElMessage.error(error.message || '注册失败')
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
  padding: 30px;
}

.login-card h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.login-form {
  margin-top: 20px;
}
</style>

