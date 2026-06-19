<template>
  <div class="loan-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>借贷管理</span>
          <el-button type="primary" @click="showAddDialog = true">新增借贷</el-button>
        </div>
      </template>
      <el-table :data="loans" style="width: 100%" stripe>
        <el-table-column prop="type" label="类型" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'LEND' ? 'success' : 'warning'">
              {{ scope.row.type === 'LEND' ? '借出' : '借入' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="counterparty" label="对方" width="100" />
        <el-table-column prop="amount" label="金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.amount }}
          </template>
        </el-table-column>
        <el-table-column prop="interestRate" label="利率(%)" width="80">
          <template #default="scope">
            {{ scope.row.interestRate || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="loanDate" label="借款日期" width="110" />
        <el-table-column prop="dueDate" label="还款日期" width="110" />
        <el-table-column prop="repaidAmount" label="已还金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.repaidAmount || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑借贷对话框 -->
    <el-dialog v-model="showAddDialog" :title="isEdit ? '编辑借贷' : '新增借贷'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="借贷类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio label="LEND">借出</el-radio>
            <el-radio label="BORROW">借入</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="对方" prop="counterparty">
          <el-input v-model="form.counterparty" placeholder="请输入对方名称" />
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="form.amount" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="利率(%)" prop="interestRate">
          <el-input-number v-model="form.interestRate" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="借款日期" prop="loanDate">
          <el-date-picker v-model="form.loanDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="还款日期" prop="dueDate">
          <el-date-picker v-model="form.dueDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="关联账户" prop="accountId">
          <el-select v-model="form.accountId" style="width: 100%" clearable>
            <el-option label="无" :value="null" />
            <el-option v-for="acc in accounts" :key="acc.id" :label="acc.name" :value="acc.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注信息" />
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
import { getLoans, repayLoan, createLoan, updateLoan, deleteLoan } from '../api/loan'
import { getAccounts } from '../api/account'

const loans = ref([])
const accounts = ref([])
const showAddDialog = ref(false)
const loading = ref(false)
const formRef = ref()
const isEdit = ref(false)
const editingId = ref(null)

const form = ref({
  type: 'LEND',
  counterparty: '',
  amount: 0,
  interestRate: 0,
  loanDate: new Date(),
  dueDate: new Date(),
  accountId: null,
  remark: ''
})

const rules = {
  type: [{ required: true, message: '请选择借贷类型', trigger: 'change' }],
  counterparty: [{ required: true, message: '请输入对方名称', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  loanDate: [{ required: true, message: '请选择借款日期', trigger: 'change' }],
  dueDate: [{ required: true, message: '请选择还款日期', trigger: 'change' }]
}

const getStatusName = (status) => {
  const map = {
    'UNPAID': '未还',
    'PARTIAL': '部分还',
    'PAID': '已还',
    'OVERDUE': '逾期'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'UNPAID': 'warning',
    'PARTIAL': 'info',
    'PAID': 'success',
    'OVERDUE': 'danger'
  }
  return map[status] || ''
}

const loadLoans = async () => {
  try {
    loading.value = true
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户信息，请重新登录')
      return
    }
    
    const response = await getLoans(userId)
    loans.value = Array.isArray(response) ? response : (response?.data || [])
  } catch (error) {
    console.error('加载借贷记录失败:', error)
    ElMessage.error('加载借贷记录失败')
  } finally {
    loading.value = false
  }
}

const loadAccounts = async () => {
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      return
    }
    accounts.value = await getAccounts(userId)
  } catch (error) {
    console.error('加载账户失败:', error)
  }
}

const handleSave = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const userId = localStorage.getItem('userId')
        if (!userId) {
          ElMessage.error('未找到用户信息，请重新登录')
          return
        }

        // 转换日期格式为 YYYY-MM-DD
        const loanDateStr = form.value.loanDate instanceof Date 
          ? form.value.loanDate.toISOString().split('T')[0]
          : form.value.loanDate
        const dueDateStr = form.value.dueDate instanceof Date
          ? form.value.dueDate.toISOString().split('T')[0]
          : form.value.dueDate

        const loanData = {
          type: form.value.type,
          counterparty: form.value.counterparty,
          amount: form.value.amount,
          interestRate: form.value.interestRate,
          loanDate: loanDateStr,
          dueDate: dueDateStr,
          userId: parseInt(userId),
          accountId: form.value.accountId,
          remark: form.value.remark
        }

        if (isEdit.value) {
          // 编辑模式
          await updateLoan(editingId.value, loanData)
          ElMessage.success('更新借贷记录成功')
        } else {
          // 新增模式
          await createLoan(loanData)
          ElMessage.success('新增借贷记录成功')
        }
        
        showAddDialog.value = false
        isEdit.value = false
        editingId.value = null
        
        // 重置表单
        form.value = {
          type: 'LEND',
          counterparty: '',
          amount: 0,
          interestRate: 0,
          loanDate: new Date(),
          dueDate: new Date(),
          accountId: null,
          remark: ''
        }
        
        // 刷新列表
        await loadLoans()
      } catch (error) {
        console.error('保存借贷记录失败:', error)
        ElMessage.error('保存借贷记录失败')
      }
    }
  })
}

const handleEdit = (row) => {
  isEdit.value = true
  editingId.value = row.id
  form.value = {
    type: row.type,
    counterparty: row.counterparty,
    amount: row.amount,
    interestRate: row.interestRate || 0,
    loanDate: new Date(row.loanDate),
    dueDate: new Date(row.dueDate),
    accountId: row.accountId || null,
    remark: row.remark || ''
  }
  showAddDialog.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条借贷记录吗？', '提示', {
      type: 'warning'
    })
    await deleteLoan(row.id)
    ElMessage.success('删除成功')
    loadLoans()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleRepay = async (row) => {
  try {
    const response = await repayLoan(row.id, { repaidAmount: row.amount })
    ElMessage.success('还款成功')
    await loadLoans()
  } catch (error) {
    console.error('还款失败:', error)
    ElMessage.error('还款失败')
  }
}

onMounted(() => {
  loadLoans()
  loadAccounts()
})
</script>

<style scoped>
.loan-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

