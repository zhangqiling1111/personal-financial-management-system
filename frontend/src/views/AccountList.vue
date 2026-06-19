<template>
  <div class="account-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>账户管理</span>
          <el-button type="primary" @click="handleOpenAddDialog">新增账户</el-button>
        </div>
      </template>
      <el-table :data="accounts" style="width: 100%">
        <el-table-column prop="name" label="账户名称" />
        <el-table-column prop="type" label="类型">
          <template #default="scope">
            {{ getTypeName(scope.row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="余额">
          <template #default="scope">
            ¥{{ scope.row.balance }}
          </template>
        </el-table-column>
        <el-table-column prop="bankName" label="银行名称" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-if="scope.row.status === 'ACTIVE'" size="small" type="danger" @click="handleFreeze(scope.row)">冻结</el-button>
            <el-button v-else-if="scope.row.status === 'FROZEN'" size="small" type="warning" @click="handleUnfreeze(scope.row)">解冻</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showAddDialog" :title="isEdit ? '编辑账户' : '新增账户'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="账户名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="账户类型" prop="type">
          <el-select v-model="form.type" style="width: 100%" :disabled="isEdit">
            <el-option label="银行卡" value="BANK_CARD" />
            <el-option label="现金" value="CASH" />
            <el-option label="电子钱包" value="E_WALLET" />
            <el-option label="投资账户" value="INVESTMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="余额" prop="balance">
          <el-input-number v-model="form.balance" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="银行名称" v-if="form.type === 'BANK_CARD'" prop="bankName">
          <el-input v-model="form.bankName" />
        </el-form-item>
        <el-form-item label="卡号" v-if="form.type === 'BANK_CARD'" prop="cardNumber">
          <el-input v-model="form.cardNumber" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave">{{ isEdit ? '更新' : '确定' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAccounts, createAccount, updateAccount, freezeAccount, unfreezeAccount } from '../api/account'

const accounts = ref([])
const showAddDialog = ref(false)
const formRef = ref()
const isEdit = ref(false)
const editingId = ref(null)
const userId = localStorage.getItem('userId')
const form = ref({
  userId: parseInt(userId) || 1,
  name: '',
  type: 'BANK_CARD',
  balance: 0,
  bankName: '',
  cardNumber: ''
})

const rules = {
  name: [{ required: true, message: '请输入账户名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择账户类型', trigger: 'change' }],
  balance: [{ required: true, message: '请输入余额', trigger: 'blur' }],
  bankName: [{ required: true, message: '请输入银行名称', trigger: 'blur' }],
  cardNumber: [{ required: true, message: '请输入卡号', trigger: 'blur' }]
}

const getTypeName = (type) => {
  const map = {
    'BANK_CARD': '银行卡',
    'CASH': '现金',
    'E_WALLET': '电子钱包',
    'INVESTMENT': '投资账户'
  }
  return map[type] || type
}

const getStatusName = (status) => {
  const map = {
    'ACTIVE': '正常',
    'FROZEN': '冻结',
    'CLOSED': '注销'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'ACTIVE': 'success',
    'FROZEN': 'warning',
    'CLOSED': 'info'
  }
  return map[status] || ''
}

const loadAccounts = async () => {
  try {
    const currentUserId = localStorage.getItem('userId')
    if (!currentUserId) {
      ElMessage.error('未找到用户信息，请重新登录')
      return
    }
    accounts.value = await getAccounts(currentUserId)
  } catch (error) {
    ElMessage.error('加载账户列表失败')
  }
}

const handleOpenAddDialog = () => {
  isEdit.value = false
  editingId.value = null
  form.value = { userId: parseInt(userId) || 1, name: '', type: 'BANK_CARD', balance: 0, bankName: '', cardNumber: '' }
  showAddDialog.value = true
}

const handleSave = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          // 编辑模式
          await updateAccount(editingId.value, form.value)
          ElMessage.success('更新成功')
        } else {
          // 新增模式
          await createAccount(form.value)
          ElMessage.success('添加成功')
        }
        showAddDialog.value = false
        isEdit.value = false
        editingId.value = null
        form.value = { userId: parseInt(userId) || 1, name: '', type: 'BANK_CARD', balance: 0, bankName: '', cardNumber: '' }
        loadAccounts()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
      }
    }
  })
}

const handleEdit = (row) => {
  isEdit.value = true
  editingId.value = row.id
  form.value = {
    userId: row.userId,
    name: row.name,
    type: row.type,
    balance: row.balance || 0,
    bankName: row.bankName || '',
    cardNumber: row.cardNumber || ''
  }
  showAddDialog.value = true
}

const handleFreeze = async (row) => {
  try {
    await freezeAccount(row.id)
    ElMessage.success('冻结成功')
    loadAccounts()
  } catch (error) {
    ElMessage.error('冻结失败')
  }
}

const handleUnfreeze = async (row) => {
  try {
    await unfreezeAccount(row.id)
    ElMessage.success('解冻成功')
    loadAccounts()
  } catch (error) {
    ElMessage.error('解冻失败')
  }
}

onMounted(() => {
  loadAccounts()
})
</script>

<style scoped>
.account-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

