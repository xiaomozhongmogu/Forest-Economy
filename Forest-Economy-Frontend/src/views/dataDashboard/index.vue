<template>
  <div class="dashboard-page-container">
    <PageHeader title="数据看板" description="在这里查看林下经济产业的各项数据统计分析。" />

    <el-card class="chart-card" shadow="hover">
      <template #header>
        <div class="chart-header">
          <span>林下农业年产量趋势</span>
        </div>
      </template>

      <div class="chart-content">
        <div id="area-chart" ref="areaChart"></div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import PageHeader from '@/components/PageHeader.vue' // 假设 PageHeader 组件在此路径

// 响应式引用
const areaChart = ref(null)
let chart = null

// 初始化图表
const initChart = () => {
  const chartDom = areaChart.value
  if (!chartDom) {
    console.error('图表DOM元素未找到')
    return
  }

  chart = echarts.init(chartDom)

  const option = {
    // 注意：这里的 title 已被移至 el-card 的 header 中，以实现更好的布局控制和样式统一
    // title: { text: '林下农业年产量趋势' },
    tooltip: {
      show: true,
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.9)',
      borderColor: '#ccc',
      borderWidth: 1,
      padding: 10,
      textStyle: {
        color: '#333',
        fontSize: 14,
      },
      extraCssText: 'z-index: 100',
      formatter: function (params) {
        let result = params[0].name + '年<br/>'
        params.forEach((item) => {
          result +=
            '<span style="display:inline-block;width:10px;height:10px;border-radius:50%;background-color:' +
            item.color +
            ';margin-right:5px;"></span>' +
            item.seriesName +
            ': ' +
            item.value +
            '吨<br/>'
        })
        return result
      },
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985',
        },
      },
    },
    legend: {
      data: ['食用菌', '中药材', '山野菜', '林果', '养殖产品'],
    },
    toolbox: {
      feature: {
        saveAsImage: {},
      },
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true,
    },
    xAxis: [
      {
        type: 'category',
        boundaryGap: false,
        name: '年份',
        data: ['2015', '2016', '2017', '2018', '2019', '2020', '2021', '2022', '2023', '2024'],
      },
    ],
    yAxis: [
      {
        type: 'value',
        name: '产量（吨）',
        axisLabel: {
          formatter: '{value} 吨',
        },
      },
    ],
    series: [
      {
        name: '食用菌',
        type: 'line',
        stack: '总量',
        areaStyle: {},
        emphasis: {
          focus: 'series',
        },
        data: [120, 145, 160, 190, 220, 260, 290, 320, 370, 410],
      },
      {
        name: '中药材',
        type: 'line',
        stack: '总量',
        areaStyle: {},
        emphasis: {
          focus: 'series',
        },
        data: [80, 95, 110, 125, 155, 180, 210, 240, 265, 290],
      },
      {
        name: '山野菜',
        type: 'line',
        stack: '总量',
        areaStyle: {},
        emphasis: {
          focus: 'series',
        },
        data: [150, 165, 185, 210, 240, 270, 310, 350, 390, 430],
      },
      {
        name: '林果',
        type: 'line',
        stack: '总量',
        areaStyle: {},
        emphasis: {
          focus: 'series',
        },
        data: [320, 350, 390, 430, 480, 530, 590, 650, 720, 790],
      },
      {
        name: '养殖产品',
        type: 'line',
        stack: '总量',
        label: {
          show: true,
          position: 'top',
        },
        areaStyle: {},
        emphasis: {
          focus: 'series',
        },
        data: [220, 250, 290, 340, 400, 470, 550, 640, 730, 830],
      },
    ],
  }

  chart.setOption(option)
}

// 重置图表大小
const resizeChart = () => {
  if (chart) {
    chart.resize()
  }
}

// 生命周期钩子
onMounted(() => {
  nextTick(() => {
    initChart()
  })
  window.addEventListener('resize', resizeChart)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeChart)
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>

<style scoped>
/* 沿用并优化之前的设计风格 */
:root {
  --primary-green: #556b2f;
  --light-green: #6c8145;
  --border-color: #e8e0d0;
  --background-color-page: #fdfbf7;
  --background-color-card: #ffffff;
  --text-color-primary: #3c2a1a;
  --text-color-secondary: #7d7060;
}

.dashboard-page-container {
  padding: 24px;
  background-color: var(--background-color-page);
  min-height: 100vh;
}

/* 包含图表的卡片样式 */
.chart-card {
  margin-top: 24px; /* 与 PageHeader 保持间距 */
  border-radius: 12px;
  border: 1px solid var(--border-color);
  transition: box-shadow 0.3s ease-in-out;
  background-color: var(--background-color-card);
}

.chart-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.chart-header {
  font-size: 18px;
  font-weight: 600;
  color: var(--primary-green);
}

/* 图表容器 */
#area-chart {
  width: 100%;
  height: 500px; /* 保持原有的高度 */
  background-color: transparent; /* 设置为透明，以融入卡片背景 */
}

/* 深度选择器，微调 Element Plus 组件内部样式 */
:deep(.el-card__header) {
  border-bottom: 1px solid #f0ebe5;
}

:deep(.el-card__body) {
  padding: 10px; /* 可以根据需要调整卡片内容区域的内边距 */
}
</style>
