<template>
  <div class="transaction-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>收支记录</span>
          <el-button type="primary" @click="showAddDialog = true">新增记录</el-button>
        </div>
      </template>
      <el-table :data="transactions" style="width: 100%" stripe>
        <el-table-column prop="transactionTime" label="交易时间" width="160" />
        <el-table-column prop="type" label="类型" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'INCOME' ? 'success' : 'danger'">
              {{ scope.row.type === 'INCOME' ? '收入' : '支出' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="100">
          <template #default="scope">
            <span :style="{ color: scope.row.type === 'INCOME' ? '#67c23a' : '#f56c6c' }">
              {{ scope.row.type === 'INCOME' ? '+' : '-' }}¥{{ scope.row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="category.name" label="分类" width="100" />
        <el-table-column prop="account.name" label="账户" width="120" />
        <el-table-column prop="remark" label="备注" min-width="150" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showAddDialog" :title="isEdit ? '编辑收支记录' : '新增收支记录'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio label="INCOME">收入</el-radio>
            <el-radio label="EXPENSE">支出</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="form.amount" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="时间" prop="transactionTime">
          <el-date-picker v-model="form.transactionTime" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="账户" prop="accountId">
          <el-select v-model="form.accountId" style="width: 100%">
            <el-option v-for="acc in accounts" :key="acc.id" :label="acc.name" :value="acc.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" style="width: 100%" clearable>
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTransactions, createTransaction, deleteTransaction, updateTransaction } from '../api/transaction'
import { getAccounts } from '../api/account'
import { getCategories } from '../api/category'

const transactions = ref([])
const accounts = ref([])
const categories = ref([])
const showAddDialog = ref(false)
const formRef = ref()
const isEdit = ref(false)
const editingId = ref(null)
const userId = localStorage.getItem('userId')
const form = ref({
  userId: parseInt(userId) || 1,
  type: 'EXPENSE',
  amount: 0,
  transactionTime: new Date(),
  accountId: null,
  categoryId: null,
  remark: ''
})

const rules = {
  type: [{ required: true, message: '请选择交易类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  transactionTime: [{ required: true, message: '请选择交易时间', trigger: 'change' }],
  accountId: [{ required: true, message: '请选择账户', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const loadTransactions = async () => {
  try {
    const currentUserId = localStorage.getItem('userId')
    if (!currentUserId) {
      ElMessage.error('未找到用户信息，请重新登录')
      return
    }
    transactions.value = await getTransactions(currentUserId)
  } catch (error) {
    ElMessage.error('加载记录失败')
  }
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
    ElMessage.error('加载账户失败')
  }
}

const loadCategories = async () => {
  try {
    const currentUserId = localStorage.getItem('userId')
    if (!currentUserId) {
      ElMessage.error('未找到用户信息，请重新登录')
      return
    }
    categories.value = await getCategories(currentUserId)
  } catch (error) {
    ElMessage.error('加载分类失败')
  }
}

const handleSave = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          // 编辑模式
          await updateTransaction(editingId.value, form.value)
          ElMessage.success('更新成功')
        } else {
          // 新增模式
          await createTransaction(form.value)
          ElMessage.success('添加成功')
        }
        showAddDialog.value = false
        isEdit.value = false
        editingId.value = null
        const currentUserId = localStorage.getItem('userId')
        form.value = {
          userId: parseInt(currentUserId) || 1,
          type: 'EXPENSE',
          amount: 0,
          transactionTime: new Date(),
          accountId: null,
          categoryId: null,
          remark: ''
        }
        loadTransactions()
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
    type: row.type,
    amount: row.amount,
    transactionTime: new Date(row.transactionTime),
    accountId: row.accountId,
    categoryId: row.categoryId,
    remark: row.remark || ''
  }
  showAddDialog.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
      type: 'warning'
    })
    await deleteTransaction(row.id)
    ElMessage.success('删除成功')
    loadTransactions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadTransactions()
  loadAccounts()
  loadCategories()
})
</script>

<style scoped>
.transaction-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

