<template>
  <div class="farmer-page-container">
    <PageHeader
      title="农户信息管理"
      description="在这里查询、添加、编辑和管理农户信息。"
      button-text="新增农户"
      @button-click="openDialog('add')"
    />

    <QueryCard @query="handleQuery" @reset="handleReset">
      <el-form-item label="农户姓名">
        <el-input v-model="queryForm.name" placeholder="请输入农户姓名" clearable></el-input>
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="queryForm.phone" placeholder="请输入联系电话" clearable></el-input>
      </el-form-item>
    </QueryCard>

    <el-table :data="farmerList" height="400" style="width: 100%">
      <el-table-column prop="username" label="农户姓名" width="180" align="center" />
      <el-table-column prop="phoneNumber" label="联系电话" width="180" align="center" />
      <el-table-column prop="residenceAddress" label="家庭住址" align="center" />
      <el-table-column prop="cropName" label="种植作物" width="180" align="center" />
      <el-table-column prop="actions" label="操作" width="200" align="center">
        <template #default="scope">
          <el-button size="small" @click="openDialog('edit', scope.row)"
            ><el-icon><EditPen /></el-icon>编辑</el-button
          >
          <el-button size="small" type="danger" @click="confirmDelete(scope.row)"
            ><el-icon><Delete /></el-icon>删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-if="pagination.total > 0"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pagination.currentPage"
      :page-size="pagination.pageSize"
      :total="pagination.total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      class="farmer-pagination"
    ></el-pagination>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" center>
      <template #header>
        <div class="custom-dialog-header">
          <h2 class="custom-dialog-title">{{ dialogTitle }}</h2>
        </div>
      </template>
      <el-form
        :model="currentFarmerForm"
        :rules="formRules"
        ref="farmerFormRef"
        label-width="100px"
      >
        <el-form-item label="农户姓名" prop="username">
          <el-input v-model="currentFarmerForm.username"></el-input>
        </el-form-item>
        <el-form-item label="联系电话" prop="phoneNumber">
          <el-input v-model="currentFarmerForm.phoneNumber"></el-input>
        </el-form-item>
        <el-form-item v-if="isEditMode" label="地址" prop="residenceAddress">
          <el-input v-model="currentFarmerForm.residenceAddress"></el-input>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button class="custom-green-button" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { EditPen, Delete } from '@element-plus/icons-vue'
import { getFarmerListApi, updateFarmerApi, deleteFarmerApi } from '@/api/farmer'
import { registerApi } from '@/api/register'

// 查询表单的数据模型
const queryForm = ref({
  name: '',
  phone: '',
})

// 表格数据
const farmerList = ref([])
// 加载状态
const loading = ref(false)

// 分页配置
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0,
})

// 对话框相关状态
const dialogVisible = ref(false)
const dialogTitle = ref('新建农户')
const currentFarmerForm = ref({})
const isEditMode = ref(false)
const farmerFormRef = ref(null)

// 表单校验规则
const formRules = reactive({
  username: [
    { required: true, message: '请输入农户姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' },
  ],
  phoneNumber: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' },
  ],
  residenceAddress: [{ required: true, message: '请输入地址', trigger: 'blur' }],
})

/**
 * @description "查询"按钮点击事件
 */
const handleQuery = () => {
  pagination.currentPage = 1
  getFarmerList()
}

/**
 * @description "重置"按钮点击事件
 */
const handleReset = () => {
  queryForm.value.name = ''
  queryForm.value.phone = ''
  handleQuery() // 重置后重新查询
}

/**
 * @description 分页：每页显示条数变化
 * @param {number} newSize
 */
const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  getFarmerList()
}

/**
 * @description 分页：当前页码变化
 * @param {number} newPage
 */
const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  getFarmerList()
}

//根据情况变换表单
const openDialog = (mode, row = {}) => {
  isEditMode.value = mode === 'edit'
  dialogTitle.value = isEditMode.value ? '编辑农户信息' : '新建农户'
  dialogVisible.value = true

  nextTick(() => {
    const form = farmerFormRef.value
    if (!form) return

    form.resetFields()

    if (isEditMode.value) {
      currentFarmerForm.value = { ...row }
    } else {
      currentFarmerForm.value = {
        username: '',
        phoneNumber: '',
        residenceAddress: '',
        password: '000000', // 默认密码
      }
    }
  })
}

/**
 * @description 核心数据获取方法
 * 根据查询条件和分页参数，从后端获取农户列表
 */
const getFarmerList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.currentPage,
      pageSize: pagination.pageSize,
      username: queryForm.value.name || undefined,
      phoneNumber: queryForm.value.phone || undefined,
    }

    console.log('正在发送查询请求，参数为:', params)

    const res = await getFarmerListApi(params)

    if (res && res.data) {
      farmerList.value = res.data.rows
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error('获取农户数据失败:', error)
    ElMessage.error('获取数据失败！')
  } finally {
    loading.value = false
  }
}

const addFarmer = async () => {
  const res = await registerApi({
    username: currentFarmerForm.value.username,
    phoneNumber: currentFarmerForm.value.phoneNumber,
    password: currentFarmerForm.value.password,
  })
  if (res.code === 1) {
    ElMessage.success('农户信息新建成功！')
  } else {
    ElMessage.error(res.message || '新建农户信息失败！')
  }
  console.log('Adding farmer:', currentFarmerForm.value)
}

const editFarmer = async () => {
  const res = await updateFarmerApi({
    id: currentFarmerForm.value.id,
    username: currentFarmerForm.value.username,
    phoneNumber: currentFarmerForm.value.phoneNumber,
    residenceAddress: currentFarmerForm.value.residenceAddress,
  })
  if (res.code === 1) {
    ElMessage.success('农户信息更新成功！')
  } else {
    ElMessage.error(res.message || '更新农户信息失败！')
  }
  console.log('Editing farmer:', currentFarmerForm.value)
}

const confirmDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除农户 "${row.username}" 吗？此操作不可撤销。`, // 提示可以更明确一些
    '删除确认', // 标题也可以更具体
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
    },
  )
    .then(async () => {
      // 用户点击了“确定删除”
      try {
        const res = await deleteFarmerApi(row.id)

        // 假设 code 为 1 代表成功
        if (res && res.code === 1) {
          ElMessage.success('删除农户成功！')
          // 删除成功后，刷新列表以显示最新数据
          getFarmerList()
        } else {
          // 如果后端处理失败，也给出提示
          ElMessage.error(res.message || '删除失败，请重试！')
        }
      } catch (error) {
        // 网络请求本身发生错误（比如网络不通）
        console.error('删除农户失败:', error)
        ElMessage.error(error.message || '删除失败，请检查网络或联系管理员！')
      }
    })
    .catch(() => {
      // 用户点击了“取消”
      ElMessage.info('已取消删除')
    })
}

const handleSubmit = () => {
  if (!isEditMode.value) {
    farmerFormRef.value.clearValidate('residenceAddress')
  }

  farmerFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEditMode.value) {
          await editFarmer()
        } else {
          await addFarmer()
        }
        dialogVisible.value = false
        getFarmerList() // 成功提交后刷新列表
      } catch (error) {
        console.error('提交农户信息失败:', error)
        ElMessage.error('操作失败，请重试！')
      }
    } else {
      ElMessage.warning('请检查表单填写是否正确！')
      return false
    }
  })
}

// --- 生命周期钩子 ---
onMounted(() => {
  getFarmerList() // 页面加载时获取初始数据
})
</script>

<style scoped>
/* 1. 基础和全局样式 */
:root {
  --primary-green: #556b2f;
  --light-green: #6c8145;
  --border-color: #e8e0d0;
  --background-color-page: #fdfbf7;
  --background-color-card: #ffffff;
  --text-color-primary: #3c2a1a;
  --text-color-secondary: #7d7060;
}

.farmer-page-container {
  padding: 24px;
  background-color: var(--background-color-page);
  min-height: 100vh;
}

.custom-green-button {
  background-color: var(--primary-green) !important;
  color: white !important;
  border-color: var(--primary-green) !important;
  transition: all 0.3s;
}

.custom-green-button:hover,
.custom-green-button:focus {
  background-color: var(--light-green) !important;
  border-color: var(--light-green) !important;
  color: white !important;
}

/* 4. 农户列表和卡片 */
.farmer-list-container {
  min-height: 200px; /* 防止加载时页面抖动 */
}

.farmer-list-space {
  width: 100%;
}

.farmer-card {
  border-radius: 12px;
  border: 1px solid var(--border-color);
  transition: box-shadow 0.3s ease-in-out;
}

.farmer-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.farmer-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: var(--primary-green);
}

.farmer-name {
  display: flex;
  align-items: center;
  gap: 8px; /* 图标和文字的间距 */
}

.farmer-actions {
  display: flex;
  gap: 10px;
}

.farmer-details {
  display: flex;
  flex-direction: column;
  gap: 12px; /* 详情项之间的垂直间距 */
  font-size: 15px;
  color: var(--text-color-primary);
  line-height: 1.7;
  padding: 0 4px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px; /* 图标和文字的间距 */
  color: var(--text-color-secondary);
}
.detail-item span {
  color: var(--text-color-primary);
}

/* 5. 分页 */
.farmer-pagination {
  margin-top: 24px;
  justify-content: flex-end; /* Element Plus 5+ 使用 justify-content */
  text-align: right; /* 兼容旧版 */
}

/* 6. 弹窗样式 */
.dialog-footer {
  text-align: right;
}

:deep(.el-dialog__header) {
  border-bottom: 1px solid var(--border-color);
  padding-bottom: 15px;
  text-align: left;
}

.custom-dialog-header {
  text-align: left;
  padding-bottom: 0;
}

.custom-dialog-title {
  font-weight: 600;
  font-size: large;
  color: var(--primary-green);
  margin: 0;
  display: block;
}

:deep(.el-card__header) {
  border-bottom: 1px solid #f0ebe5;
}
</style>
