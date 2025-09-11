<template>
  <div class="crop-page-container">
    <PageHeader title="作物信息查询" description="在这里查询作物信息及其关联的农户详情。" />

    <QueryCard @query="handleQuery" @reset="handleReset">
      <el-form-item label="作物名称">
        <el-input v-model="queryForm.cropName" placeholder="请输入作物名称" clearable></el-input>
      </el-form-item>
    </QueryCard>

    <el-table :data="cropList" height="500" style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="作物ID" width="100" align="center" />
      <el-table-column prop="cropName" label="作物名称" width="200" align="center" />
      <el-table-column prop="otherName" label="别名" width="200" align="center" />
      <el-table-column prop="cropQuantity" label="总产量" sortable align="center" />
      <el-table-column label="操作" width="220" align="center" fixed="right">
        <template #default="scope">
          <el-button size="small" type="primary" plain @click="showFarmerDetails(scope.row)">
            <el-icon><View /></el-icon> 查看详情
          </el-button>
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
      class="crop-pagination"
    ></el-pagination>

    <el-drawer v-model="drawerVisible" :title="drawerTitle" direction="rtl" size="50%">
      <div class="drawer-content" v-loading="detailLoading">
        <el-table :data="cropDetailsList" border height="100%">
          <el-table-column label="农户名称" prop="username" align="center" />
          <el-table-column label="地块名称" prop="plotName" align="center" />
          <el-table-column label="联系电话" prop="phoneNumber" align="center" />
          <el-table-column label="种植产量" prop="yield" sortable align="center" />
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { View } from '@element-plus/icons-vue'
import { getCropListApi, getCropDetailListApi } from '@/api/crop'
import PageHeader from '@/components/PageHeader.vue'
import QueryCard from '@/components/QueryCard.vue'

// --- 响应式状态 ---
const queryForm = ref({ cropName: '' })
const cropList = ref([])
const loading = ref(false)
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0,
})

const drawerVisible = ref(false)
const selectedCrop = ref({})
const drawerTitle = computed(() => {
  return `作物 "${selectedCrop.value.cropName || ''}" 的关联农户列表`
})

const cropDetailsList = ref([])
const detailLoading = ref(false)

// --- 方法 ---
const getCropList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.currentPage,
      pageSize: pagination.pageSize,
      cropName: queryForm.value.cropName || undefined,
    }
    const res = await getCropListApi(params)
    if (res && res.code === 1) {
      cropList.value = res.data.rows
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error('获取作物数据失败:', error)
    ElMessage.error('获取数据失败！')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  pagination.currentPage = 1
  getCropList()
}

const handleReset = () => {
  queryForm.value.cropName = ''
  handleQuery()
}

const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  getCropList()
}

const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  getCropList()
}

const showFarmerDetails = async (row) => {
  // a. 设置标题和打开抽屉
  selectedCrop.value = row
  drawerVisible.value = true

  // b. 清空旧数据并进入加载状态
  cropDetailsList.value = []
  detailLoading.value = true

  try {
    // c. 根据作物ID，调用新的API来获取详情数据
    const res = await getCropDetailListApi(row.id)
    if (res && res.code === 1) {
      // d. 将获取到的详情数据赋值给新的响应式变量
      cropDetailsList.value = res.data
    } else {
      ElMessage.error(res.message || '获取详情失败！')
    }
  } catch (error) {
    console.error('获取作物详情失败:', error)
    ElMessage.error('获取详情数据失败！')
  } finally {
    // e. 关闭加载状态
    detailLoading.value = false
  }
}

onMounted(() => {
  getCropList()
})
</script>

<style scoped>
:root {
  --primary-green: #556b2f;
  --light-green: #6c8145;
  --border-color: #e8e0d0;
  --background-color-page: #fdfbf7;
}

.crop-page-container {
  padding: 24px;
  background-color: var(--background-color-page);
  min-height: 100vh;
}

.crop-pagination {
  margin-top: 24px;
  justify-content: flex-end;
}

.drawer-content {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.drawer-content .el-table {
  flex-grow: 1;
}
</style>
