<template>
  <div class="plot-page-container">
    <PageHeader
      title="地块信息管理"
      description="在这里查询、添加、编辑和管理地块信息。"
      button-text="新增地块"
      @button-click="openDialog('add')"
    />

    <QueryCard @query="handleQuery" @reset="handleReset">
      <el-form-item label="地块编号">
        <el-input v-model="queryForm.id" placeholder="请输入地块编号" clearable></el-input>
      </el-form-item>
      <el-form-item label="地块负责人">
        <el-input v-model="queryForm.username" placeholder="请输入负责人姓名" clearable></el-input>
      </el-form-item>
      <el-form-item label="种植作物">
        <el-input v-model="queryForm.cropName" placeholder="请输入作物名称" clearable></el-input>
      </el-form-item>
    </QueryCard>

    <el-table :data="plotList" height="400" style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="地块编号" width="100" align="center" />
      <el-table-column prop="username" label="地块负责人" width="150" align="center" />
      <el-table-column prop="plotName" label="地块名称" align="center" />
      <el-table-column prop="cropName" label="种植作物" width="200" align="center" />
      <el-table-column label="操作" width="280" align="center">
        <template #default="scope">
          <el-button size="small" @click="openDialog('edit', scope.row)"
            ><el-icon><EditPen /></el-icon>编辑</el-button
          >
          <el-button size="small" type="danger" @click="confirmDelete(scope.row)"
            ><el-icon><Delete /></el-icon>删除</el-button
          >
          <el-button size="small" type="primary" @click="goToMap(scope.row)"
            ><el-icon><MapLocation /></el-icon>查看地图</el-button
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
      class="plot-pagination"
    ></el-pagination>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px" center>
      <template #header>
        <div class="custom-dialog-header">
          <h2 class="custom-dialog-title">{{ dialogTitle }}</h2>
        </div>
      </template>
      <el-form :model="currentPlotForm" :rules="formRules" ref="plotFormRef" label-width="100px">
        <el-form-item label="地块编号" prop="id">
          <el-input v-model="currentPlotForm.id" placeholder="请输入地块编号，例如：66"></el-input>
        </el-form-item>
        <el-form-item label="地块负责人" prop="username">
          <el-input v-model="currentPlotForm.username" placeholder="请输入负责人姓名"></el-input>
        </el-form-item>
        <el-form-item label="种植作物" prop="cropName">
          <el-input v-model="currentPlotForm.cropName" placeholder="请输入作物名称"></el-input>
        </el-form-item>
        <el-form-item label="地块名称" prop="plotName">
          <el-input v-model="currentPlotForm.plotName" placeholder="请输入地块的名称">
            <template #append>
              <el-button :icon="MapLocation" @click="selectFromMap">地图辅助</el-button>
            </template>
          </el-input>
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
import { EditPen, Delete, MapLocation } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import QueryCard from '@/components/QueryCard.vue'
import { getPlotListApi, createPlotApi, updatePlotApi, deletePlotApi } from '@/api/plot'

// --- 响应式状态 ---

const queryForm = ref({
  id: '',
  username: '',
  cropName: '',
})

const plotList = ref([])
const loading = ref(false)

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0,
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增地块')
const currentPlotForm = ref({})
const isEditMode = ref(false)
const plotFormRef = ref(null)

// 【核心修改点】增加对 plotName 的必填校验
const formRules = reactive({
  id: [{ required: true, message: '请输入地块编号', trigger: 'blur' }],
  username: [{ required: true, message: '请输入地块负责人', trigger: 'blur' }],
  cropName: [{ required: true, message: '请输入种植作物', trigger: 'blur' }],
  plotName: [{ required: true, message: '请输入地块名称', trigger: 'blur' }],
})

// --- 方法 ---

const handleQuery = () => {
  pagination.currentPage = 1
  getPlotList()
}

const handleReset = () => {
  queryForm.value.id = ''
  queryForm.value.username = ''
  queryForm.value.cropName = ''
  handleQuery()
}

const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  getPlotList()
}

const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  getPlotList()
}

/**
 * @description 打开新增/编辑弹窗
 */
const openDialog = (mode, row = {}) => {
  isEditMode.value = mode === 'edit'
  dialogTitle.value = isEditMode.value ? '编辑地块信息' : '新增地块'
  dialogVisible.value = true

  nextTick(() => {
    plotFormRef.value?.resetFields()
    if (isEditMode.value) {
      currentPlotForm.value = { ...row }
    } else {
      currentPlotForm.value = {
        id: '',
        username: '',
        cropName: '',
        plotName: '',
      }
    }
  })
}

/**
 * @description 提交表单（新增/编辑）
 */
const handleSubmit = () => {
  plotFormRef.value.validate(async (valid) => {
    if (valid) {
      // 准备一个基础的、包含表单所有字段的 payload
      const payload = {
        id: Number(currentPlotForm.value.id),
        username: currentPlotForm.value.username,
        cropName: currentPlotForm.value.cropName,
        plotName: currentPlotForm.value.plotName,
      }

      try {
        if (isEditMode.value) {
          // 【编辑模式】
          // 1. 获取原始行数据中的坐标信息
          const originalRow = plotList.value.find((item) => item.id === payload.id)
          const coordinateString = originalRow
            ? originalRow.coordinate
            : '{"type":"Polygon","coordinates":[]}'

          // 2. 将坐标添加到 payload 中
          payload.coordinate = coordinateString

          // 3. 调用更新接口
          const res = await updatePlotApi(payload)
          if (res && res.code === 1) {
            ElMessage.success('地块信息更新成功！')
          } else {
            ElMessage.error(res.message || '更新失败！')
          }
        } else {
          // 【新增模式】
          // 1. 使用预设的默认坐标
          payload.coordinate =
            '{"type": "Polygon", "coordinates": [[[116.3, 39.9], [116.4, 39.9], [116.4, 40.0], [116.3, 40.0], [116.3, 39.9]]]}'

          // 2. 调用新增接口 (这里的逻辑你已经有了，保持不变)
          // 注意：此处是调用你之前创建的存储过程
          const res = await createPlotApi(payload)
          if (res && res.code === 1) {
            ElMessage.success('地块信息新增成功！')
          } else {
            ElMessage.error(res.message || '新增失败！')
          }
        }

        // 统一处理收尾工作
        dialogVisible.value = false
        getPlotList() // 刷新列表数据
      } catch (error) {
        console.error('提交地块信息失败:', error)
        ElMessage.error('操作失败，请重试！')
      }
    } else {
      ElMessage.warning('请检查表单填写是否正确！')
    }
  })
}

/**
 * @description   添加地块
 * @param {object} params
 */
const getPlotList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.currentPage,
      pageSize: pagination.pageSize,
      id: queryForm.value.id || undefined,
      username: queryForm.value.username || undefined,
      cropName: queryForm.value.cropName || undefined,
    }
    const res = await getPlotListApi(params)
    if (res && res.data) {
      plotList.value = res.data.rows
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error('获取地块数据失败:', error)
    ElMessage.error('获取数据失败！')
  } finally {
    loading.value = false
  }
}

/**
 * @description 删除确认
 * @param {object} row - 表格当前行的数据
 */
const confirmDelete = (row) => {
  if (!row || row.id === null || row.id === undefined) {
    ElMessage.error('无法删除：地块信息无效或缺少ID。')
    return
  }

  const plotIdentifier = row.plotName ? `"${row.plotName}" (ID: ${row.id})` : `ID 为 "${row.id}"`
  const confirmMessage = `确定要删除地块 ${plotIdentifier} 吗？此操作不可恢复。`

  ElMessageBox.confirm(confirmMessage, '删除确认', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning',
    // 3. 增加关闭前的校验，防止误触
    beforeClose: async (action, instance, done) => {
      if (action === 'confirm') {
        instance.confirmButtonLoading = true
        instance.confirmButtonText = '删除中...'
        try {
          // 4. 调用后端API执行删除
          const res = await deletePlotApi(row.id)
          if (res && res.code === 1) {
            ElMessage.success('删除地块成功！')
            // 5. 成功后刷新列表，并关闭弹窗
            getPlotList()
            done()
          } else {
            // 失败时显示后端返回的错误信息
            ElMessage.error(res.message || '删除失败，请重试！')
            done() // 同样需要关闭弹窗
          }
        } catch (error) {
          console.error('删除地块失败:', error)
          ElMessage.error('删除操作遇到网络或程序错误！')
          done()
        } finally {
          instance.confirmButtonLoading = false
          instance.confirmButtonText = '确定删除'
        }
      } else {
        // 如果点击了“取消”或关闭按钮
        done()
        ElMessage.info('已取消删除')
      }
    },
  }).catch(() => {
    // 捕获和处理用户按 ESC 键关闭弹窗的情况
    ElMessage.info('已取消删除')
  })
}

onMounted(() => {
  getPlotList()
})
</script>

<style scoped>
/* 样式部分未作修改 */
:root {
  --primary-green: #556b2f;
  --light-green: #6c8145;
  --border-color: #e8e0d0;
  --background-color-page: #fdfbf7;
  --background-color-card: #ffffff;
  --text-color-primary: #3c2a1a;
  --text-color-secondary: #7d7060;
}

.plot-page-container {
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

.plot-pagination {
  margin-top: 24px;
  justify-content: flex-end;
}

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
