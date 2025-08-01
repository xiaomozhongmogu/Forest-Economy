<template>
  <div class="market-info-page-container">
    <PageHeader
      title="林下经济作物市场价格"
      description="在这里查询、管理和分析作物市场价格数据。"
      button-text="新增价格信息"
      @button-click="openDialog('add')"
    />

    <el-card class="query-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>条件查询</span>
        </div>
      </template>
      <el-form :model="queryForm" :inline="true" class="market-info-query-form">
        <el-form-item label="作物名称">
          <el-input v-model="queryForm.cropName" placeholder="请输入作物名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="地区">
          <el-input v-model="queryForm.region" placeholder="请输入地区" clearable></el-input>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="queryForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            unlink-panels
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" color="#556B2F" @click="handleQuery"
            ><el-icon><Search /></el-icon>查询</el-button
          >
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="data-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>价格列表</span>
        </div>
      </template>
      <el-table
        :data="marketPriceList"
        style="width: 100%"
        v-loading="loading"
        ref="marketTableRef"
        @selection-change="handleSelectionChange"
        border
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column
          prop="cropName"
          label="作物名称"
          width="150"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          prop="region"
          label="地区"
          width="120"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          prop="market"
          label="市场"
          width="150"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column prop="price" label="价格" width="120">
          <template #default="{ row }">
            <span>{{ row.price.toFixed(2) }} / {{ row.unit }}</span>
          </template>
        </el-table-column>
        <el-table-column
          prop="publishDate"
          label="发布日期"
          width="180"
          align="center"
        ></el-table-column>
        <el-table-column
          prop="source"
          label="数据来源"
          min-width="150"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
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
        class="custom-pagination"
      ></el-pagination>
    </el-card>

    <el-card class="chart-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>价格走势分析</span>
        </div>
      </template>
      <div class="chart-container">
        <div v-if="selectedCropsForChart.length === 0" class="chart-placeholder">
          请在上方表格中勾选作物以显示其价格走势
        </div>
        <div v-else ref="chartDom" class="market-chart"></div>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" center>
      <template #header>
        <div class="custom-dialog-header">
          <h2 class="custom-dialog-title">{{ dialogTitle }}</h2>
        </div>
      </template>
      <el-form :model="currentPriceForm" :rules="formRules" ref="priceFormRef" label-width="100px">
        <el-form-item label="作物名称" prop="cropName">
          <el-input v-model="currentPriceForm.cropName" placeholder="例如：黑木耳"></el-input>
        </el-form-item>
        <el-form-item label="地区" prop="region">
          <el-input v-model="currentPriceForm.region" placeholder="例如：吉林长白山"></el-input>
        </el-form-item>
        <el-form-item label="市场" prop="market">
          <el-input v-model="currentPriceForm.market" placeholder="例如：长白山农贸市场"></el-input>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number
            v-model="currentPriceForm.price"
            :precision="2"
            :step="1"
            :min="0"
            controls-position="right"
            style="width: 100%"
          ></el-input-number>
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-select v-model="currentPriceForm.unit" placeholder="请选择单位" style="width: 100%">
            <el-option label="斤" value="斤"></el-option>
            <el-option label="公斤" value="公斤"></el-option>
            <el-option label="克" value="克"></el-option>
            <el-option label="吨" value="吨"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="数据来源" prop="source">
          <el-input v-model="currentPriceForm.source" placeholder="例如：市场监测中心"></el-input>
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
import { ref, reactive, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, EditPen, Delete } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 假设的组件
import PageHeader from '@/components/PageHeader.vue'

// =================================================================
// --- Mock Data & API (模拟数据与API，用于前端独立开发) ---
// =================================================================

// 辅助函数：生成历史价格数据
const generateHistoryPrices = (startDateStr, endDateStr, basePrice, fluctuation) => {
  const prices = []
  let currentDate = new Date(startDateStr)
  const endDate = new Date(endDateStr)
  while (currentDate <= endDate) {
    const price = Math.max(
      0.5,
      parseFloat((basePrice + (Math.random() - 0.5) * fluctuation * 2).toFixed(2)),
    )
    prices.push({
      date: currentDate.toISOString().slice(0, 10),
      price: price,
    })
    currentDate.setDate(currentDate.getDate() + 7) // 每周一个数据点
  }
  return prices
}

// 模拟数据库
const mockDatabase = ref([
  {
    id: 1,
    cropName: '黑木耳',
    region: '吉林长白山',
    market: '长白山农贸市场',
    price: 35.0,
    unit: '斤',
    publishDate: '2024-03-01',
    source: '市场监测中心',
    historyPrices: generateHistoryPrices('2023-01-01', '2025-07-15', 35, 5),
  },
  {
    id: 2,
    cropName: '松茸',
    region: '云南香格里拉',
    market: '香格里拉特产店',
    price: 280.0,
    unit: '斤',
    publishDate: '2024-03-05',
    source: '电商平台数据',
    historyPrices: generateHistoryPrices('2023-01-01', '2025-07-15', 280, 20),
  },
  {
    id: 3,
    cropName: '核桃',
    region: '新疆阿克苏',
    market: '阿克苏干果市场',
    price: 18.5,
    unit: '斤',
    publishDate: '2024-02-28',
    source: '农业信息网',
    historyPrices: generateHistoryPrices('2023-01-01', '2025-07-15', 18.5, 3),
  },
  {
    id: 4,
    cropName: '灵芝',
    region: '安徽大别山',
    market: '药材批发市场',
    price: 120.0,
    unit: '斤',
    publishDate: '2024-03-10',
    source: '行业协会报告',
    historyPrices: generateHistoryPrices('2023-01-01', '2025-07-15', 120, 15),
  },
  {
    id: 5,
    cropName: '人参',
    region: '吉林集安',
    market: '集安药材市场',
    price: 600.0,
    unit: '克',
    publishDate: '2024-03-08',
    source: '中药材天地网',
    historyPrices: generateHistoryPrices('2023-01-01', '2025-07-15', 600, 50),
  },
  {
    id: 6,
    cropName: '蓝莓',
    region: '黑龙江大兴安岭',
    market: '本地果蔬超市',
    price: 25.0,
    unit: '斤',
    publishDate: '2024-03-03',
    source: '消费者反馈',
    historyPrices: generateHistoryPrices('2023-01-01', '2025-07-15', 25, 4),
  },
  {
    id: 7,
    cropName: '榛子',
    region: '辽宁清原',
    market: '清原农产品市场',
    price: 22.0,
    unit: '斤',
    publishDate: '2024-02-25',
    source: '地方新闻报道',
    historyPrices: generateHistoryPrices('2023-01-01', '2025-07-15', 22, 3),
  },
  {
    id: 8,
    cropName: '五味子',
    region: '辽宁本溪',
    market: '本溪特产商店',
    price: 45.0,
    unit: '斤',
    publishDate: '2024-03-02',
    source: '网络爬取',
    historyPrices: generateHistoryPrices('2023-01-01', '2025-07-15', 45, 6),
  },
  {
    id: 9,
    cropName: '枸杞',
    region: '宁夏中宁',
    market: '中宁枸杞市场',
    price: 55.0,
    unit: '斤',
    publishDate: '2024-04-10',
    source: '电商平台',
    historyPrices: generateHistoryPrices('2023-03-01', '2025-07-15', 55, 7),
  },
  {
    id: 10,
    cropName: '藏红花',
    region: '西藏拉萨',
    market: '拉萨药材市场',
    price: 800.0,
    unit: '克',
    publishDate: '2024-04-15',
    source: '行业报告',
    historyPrices: generateHistoryPrices('2023-03-01', '2025-07-15', 800, 80),
  },
])

// 模拟查询API
const queryMarketPriceApi = (params) => {
  return new Promise((resolve) => {
    setTimeout(() => {
      let filteredData = mockDatabase.value.filter((item) => {
        const matchesCropName = params.cropName ? item.cropName.includes(params.cropName) : true
        const matchesRegion = params.region ? item.region.includes(params.region) : true
        let matchesDate = true
        if (params.startDate && params.endDate) {
          const itemPublishDate = new Date(item.publishDate)
          matchesDate =
            itemPublishDate >= new Date(params.startDate) &&
            itemPublishDate <= new Date(params.endDate)
        }
        return matchesCropName && matchesRegion && matchesDate
      })
      const total = filteredData.length
      const pageData = filteredData.slice(
        (params.page - 1) * params.pageSize,
        params.page * params.pageSize,
      )
      resolve({ code: 1, data: { rows: pageData, total: total } })
    }, 300)
  })
}

// 模拟新增API
const addMarketPriceApi = (data) => {
  return new Promise((resolve) => {
    setTimeout(() => {
      const newItem = {
        ...data,
        id: Date.now(), // 生成唯一ID
        publishDate: new Date().toISOString().slice(0, 10), // 使用当前日期
        historyPrices: generateHistoryPrices(
          new Date().toISOString().slice(0, 10),
          new Date().toISOString().slice(0, 10),
          data.price,
          data.price * 0.1,
        ), // 简单生成一个点
      }
      mockDatabase.value.unshift(newItem) // 添加到最前面
      resolve({ code: 1, message: '新增成功' })
    }, 300)
  })
}

// 模拟编辑API
const editMarketPriceApi = (data) => {
  return new Promise((resolve) => {
    setTimeout(() => {
      const index = mockDatabase.value.findIndex((item) => item.id === data.id)
      if (index !== -1) {
        mockDatabase.value[index] = { ...mockDatabase.value[index], ...data }
        resolve({ code: 1, message: '更新成功' })
      } else {
        resolve({ code: 0, message: '未找到数据' })
      }
    }, 300)
  })
}

// 模拟删除API
const deleteMarketPriceApi = (id) => {
  return new Promise((resolve) => {
    setTimeout(() => {
      const index = mockDatabase.value.findIndex((item) => item.id === id)
      if (index !== -1) {
        mockDatabase.value.splice(index, 1)
        resolve({ code: 1, message: '删除成功' })
      } else {
        resolve({ code: 0, message: '未找到数据' })
      }
    }, 300)
  })
}

// =================================================================
// --- Component Logic (组件逻辑) ---
// =================================================================

// --- 状态管理 (页面) ---
const queryForm = ref({ cropName: '', region: '', dateRange: [] })
const marketPriceList = ref([])
const loading = ref(false)
const marketTableRef = ref(null)
const pagination = reactive({ currentPage: 1, pageSize: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增价格信息')
const isEditMode = ref(false)
const currentPriceForm = ref({})
const priceFormRef = ref(null)
const formRules = reactive({
  cropName: [{ required: true, message: '请输入作物名称', trigger: 'blur' }],
  region: [{ required: true, message: '请输入地区', trigger: 'blur' }],
  market: [{ required: true, message: '请输入市场名称', trigger: 'blur' }],
  price: [{ required: true, type: 'number', message: '请输入有效的价格', trigger: 'blur' }],
  unit: [{ required: true, message: '请选择单位', trigger: 'change' }],
  source: [{ required: true, message: '请输入数据来源', trigger: 'blur' }],
})

// --- 状态管理 (图表) ---
const selectedCropsForChart = ref([])
const chartDom = ref(null)
let myChart = null
const themeColor = '#556B2F'

// --- 生命周期钩子 ---
onMounted(() => {
  getMarketPriceList()
})
onBeforeUnmount(() => {
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
  window.removeEventListener('resize', handleChartResize)
})

// --- 数据获取与处理 (页面) ---
const getMarketPriceList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.currentPage,
      pageSize: pagination.pageSize,
      cropName: queryForm.value.cropName || undefined,
      region: queryForm.value.region || undefined,
      startDate: queryForm.value.dateRange ? queryForm.value.dateRange[0] : undefined,
      endDate: queryForm.value.dateRange ? queryForm.value.dateRange[1] : undefined,
    }
    const res = await queryMarketPriceApi(params)
    if (res && res.code === 1) {
      marketPriceList.value = res.data.rows
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error('获取失败:', error)
    ElMessage.error('获取数据失败！')
  } finally {
    loading.value = false
  }
}

// --- 事件处理函数 (页面) ---
const handleQuery = () => {
  pagination.currentPage = 1
  getMarketPriceList()
}
const handleReset = () => {
  queryForm.value = { cropName: '', region: '', dateRange: [] }
  handleQuery()
}
const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  getMarketPriceList()
}
const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  getMarketPriceList()
}
const openDialog = (mode, row = {}) => {
  isEditMode.value = mode === 'edit'
  dialogTitle.value = isEditMode.value ? '编辑价格信息' : '新增价格信息'
  nextTick(() => {
    priceFormRef.value?.resetFields()
    if (isEditMode.value) {
      currentPriceForm.value = { ...row }
    } else {
      currentPriceForm.value = { price: 0, unit: '斤' }
    }
  })
  dialogVisible.value = true
}
const handleSubmit = () => {
  priceFormRef.value.validate(async (valid) => {
    if (!valid) return ElMessage.warning('请检查表单填写是否正确！')
    try {
      const apiCall = isEditMode.value ? editMarketPriceApi : addMarketPriceApi
      const res = await apiCall(currentPriceForm.value)
      if (res.code === 1) {
        ElMessage.success(res.message)
        dialogVisible.value = false
        getMarketPriceList()
      } else {
        ElMessage.error(res.message || '操作失败！')
      }
    } catch (error) {
      console.error('操作失败:', error)
      ElMessage.error('操作失败，请重试！')
    }
  })
}
const confirmDelete = (row) => {
  ElMessageBox.confirm(`确定要删除【${row.cropName}】这条价格信息吗？`, '删除确认', {
    type: 'warning',
  })
    .then(async () => {
      const res = await deleteMarketPriceApi(row.id)
      if (res.code === 1) {
        ElMessage.success('删除成功！')
        getMarketPriceList()
      } else {
        ElMessage.error(res.message)
      }
    })
    .catch(() => ElMessage.info('已取消删除'))
}
const handleSelectionChange = (selection) => {
  selectedCropsForChart.value = selection
}

// --- 图表逻辑 ---
watch(
  selectedCropsForChart,
  (newVal) => {
    if (newVal && newVal.length > 0) {
      nextTick(() => {
        if (!myChart) {
          initChart()
        } else {
          renderChart()
        }
      })
    } else {
      if (myChart) {
        myChart.dispose()
        myChart = null
      }
    }
  },
  { deep: true },
)

const handleChartResize = () => myChart?.resize()
const initChart = () => {
  if (chartDom.value && !myChart) {
    myChart = echarts.init(chartDom.value)
    window.addEventListener('resize', handleChartResize)
    renderChart()
  }
}
const renderChart = () => {
  if (!myChart) return
  const allDates = new Set()
  selectedCropsForChart.value.forEach((c) =>
    c.historyPrices?.forEach((hp) => allDates.add(hp.date)),
  )
  const xAxisData = Array.from(allDates).sort()
  const seriesData = selectedCropsForChart.value.map((crop) => ({
    name: `${crop.cropName} (${crop.region})`,
    type: 'line',
    connectNulls: true,
    smooth: true,
    data: xAxisData.map(
      (date) => crop.historyPrices?.find((hp) => hp.date === date)?.price ?? null,
    ),
    areaStyle: { opacity: 0.1 },
    emphasis: { focus: 'series' },
    tooltip: { valueFormatter: (v) => (v === null ? '-' : `${v.toFixed(2)} 元/${crop.unit}`) },
  }))
  const option = {
    title: {
      text: '作物市场价格走势',
      left: 'center',
      textStyle: { color: themeColor, fontSize: 18, fontWeight: 'bold' },
    },
    tooltip: { trigger: 'axis', confine: true, axisPointer: { type: 'cross' } },
    legend: {
      data: seriesData.map((s) => s.name),
      top: 'bottom',
      type: 'scroll',
      padding: [20, 0, 0, 0],
    },
    grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: xAxisData, axisLabel: { rotate: 30 } },
    yAxis: { type: 'value', name: '价格 (元)', axisLabel: { formatter: '{value} 元' } },
    series: seriesData,
    dataZoom: [{ type: 'inside' }, { type: 'slider', bottom: 40, height: 20 }],
  }
  myChart.setOption(option, true)
}
</script>

<style scoped>
/* 样式与之前版本完全一致，此处省略以节省空间... */
/* Styles are identical to the previous version, omitted here to save space... */
:root {
  --primary-green: #556b2f;
  --light-green: #6c8145;
  --border-color: #e8e0d0;
  --background-color-page: #fdfbf7;
  --background-color-card: #ffffff;
  --text-color-primary: #3c2a1a;
  --text-color-secondary: #7d7060;
  --text-color-tip: #a99f96;
}
.market-info-page-container {
  padding: 24px;
  background-color: var(--background-color-page);
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.query-card,
.data-card,
.chart-card {
  border-radius: 8px;
  border: 1px solid var(--border-color);
}
.card-header {
  font-weight: 600;
  font-size: 16px;
  color: var(--primary-green);
}
.market-info-query-form {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}
.custom-pagination {
  margin-top: 24px;
  justify-content: flex-end;
}
.custom-dialog-header {
  text-align: left;
}
.custom-dialog-title {
  font-weight: 600;
  font-size: large;
  color: var(--primary-green);
  margin: 0;
}
.dialog-footer {
  text-align: right;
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
}
:deep(.el-card__header) {
  border-bottom: 1px solid #f0ebe5;
}
:deep(.el-dialog__header) {
  border-bottom: 1px solid var(--border-color);
  margin-right: 0;
  padding: 16px 24px;
}
.chart-container {
  min-height: 450px;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}
.market-chart {
  width: 100%;
  height: 450px;
}
.chart-placeholder {
  color: var(--text-color-tip);
  font-size: 16px;
  text-align: center;
  padding: 20px;
}
</style>
