<template>
  <div class="dashboard-container">
    <!-- 顶部数据概览卡片 -->
    <el-row :gutter="20" class="top-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
          <div class="card-title">非遗项目总数</div>
          <div class="card-value primary">{{ dashboardData.totalProjects }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
          <div class="card-title">入驻传承人</div>
          <div class="card-value success">{{ dashboardData.totalInheritors }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
          <div class="card-title">已发布活动</div>
          <div class="card-value warning">{{ dashboardData.totalActivities }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
          <div class="card-title">濒危项目预警</div>
          <div class="card-value danger">{{ dashboardData.endangeredCount }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 中部图表区 1 -->
    <el-row :gutter="20" class="chart-row">
      <!-- 保护状态分布（饼图） -->
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <div class="chart-header">项目保护状态占比</div>
          <div class="chart-body" ref="statusChartRef"></div>
        </el-card>
      </el-col>

      <!-- 类别分布（南丁格尔玫瑰图或柱状图） -->
      <el-col :span="16">
        <el-card shadow="hover" class="chart-card">
          <div class="chart-header">非遗大类分布</div>
          <div class="chart-body" ref="categoryChartRef"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 底部图表区 2 -->
    <el-row :gutter="20" class="chart-row">
      <!-- 传承人年龄段分布（柱状图） -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div class="chart-header">传承人年龄段分布</div>
          <div class="chart-body" ref="ageChartRef"></div>
        </el-card>
      </el-col>

      <!-- 地市分布（条形图） -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div class="chart-header">十六地市项目分布（Top排名）</div>
          <div class="chart-body" ref="cityChartRef"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

// 国风系列配色
const guofengColors = ['#C83C23', '#3C6370', '#C19C74', '#798D65', '#DCD6C8', '#A0301C', '#6C5D4B']

// 数据总览
const dashboardData = ref({
  totalProjects: 0,
  totalInheritors: 0,
  totalUsers: 0,
  totalActivities: 0,
  endangeredCount: 0,
  projectByCity: [],
  projectByStatus: [],
  projectByCategory: [],
  inheritorByAge: [],
  inheritorByLevel: []
})

// 图表 DOM 引用
const statusChartRef = ref()
const categoryChartRef = ref()
const ageChartRef = ref()
const cityChartRef = ref()

// 图表实例引用（用于 resize）
let statusChart: any = null
let categoryChart: any = null
let ageChart: any = null
let cityChart: any = null

onMounted(async () => {
  await fetchData()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  statusChart?.dispose()
  categoryChart?.dispose()
  ageChart?.dispose()
  cityChart?.dispose()
})

const handleResize = () => {
  statusChart?.resize()
  categoryChart?.resize()
  ageChart?.resize()
  cityChart?.resize()
}

// 获取全量大屏数据
const fetchData = async () => {
  try {
    const res: any = await request.get('/api/admin/dashboard/overview')
    dashboardData.value = res || {}
  } catch (e) {
    console.error('获取大屏数据失败', e)
  }
}

// 初始化图表
const initCharts = () => {
  initStatusChart()
  initCategoryChart()
  initAgeChart()
  initCityChart()
}

const initStatusChart = () => {
  if (!statusChartRef.value) return
  statusChart = echarts.init(statusChartRef.value)
  const option = {
    color: ['#798D65', '#C19C74', '#C83C23'], // 对应 良好、一般、濒危 的大致情感色
    tooltip: { trigger: 'item' },
    legend: { top: '5%', left: 'center' },
    series: [
      {
        name: '保护状态',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: {
          label: { show: true, fontSize: '20', fontWeight: 'bold' }
        },
        labelLine: { show: false },
        data: dashboardData.value.projectByStatus || [] // 预期: [{value: 12, name: '濒危'}, ...]
      }
    ]
  }
  statusChart.setOption(option)
}

const initCategoryChart = () => {
  if (!categoryChartRef.value) return
  categoryChart = echarts.init(categoryChartRef.value)
  const option = {
    color: guofengColors,
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: (dashboardData.value.projectByCategory || []).map((i: any) => i.name),
      axisLabel: { interval: 0, rotate: 30 } // 标签可能较长
    },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'bar',
        barWidth: '40%',
        itemStyle: { borderRadius: [4, 4, 0, 0] },
        data: (dashboardData.value.projectByCategory || []).map((i: any) => i.value)
      }
    ]
  }
  categoryChart.setOption(option)
}

const initAgeChart = () => {
  if (!ageChartRef.value) return
  ageChart = echarts.init(ageChartRef.value)
  const option = {
    color: ['#3C6370'],
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: (dashboardData.value.inheritorByAge || []).map((i: any) => i.name)
    },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.3 },
        data: (dashboardData.value.inheritorByAge || []).map((i: any) => i.value)
      }
    ]
  }
  ageChart.setOption(option)
}

const initCityChart = () => {
  if (!cityChartRef.value) return
  cityChart = echarts.init(cityChartRef.value)
  // 因为缺少详细 geojson 地图在这里渲染较复杂，此处使用横向柱状图（条形图）代替
  const sortedCity = [...(dashboardData.value.projectByCity || [])]
    .sort((a: any, b: any) => a.value - b.value) // 升序排列，条形图从下往上

  const option = {
    color: ['#C83C23'],
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '6%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: {
      type: 'category',
      data: sortedCity.map((i: any) => i.name)
    },
    series: [
      {
        type: 'bar',
        itemStyle: { borderRadius: [0, 4, 4, 0] },
        data: sortedCity.map((i: any) => i.value)
      }
    ]
  }
  cityChart.setOption(option)
}
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.top-cards {
  .data-card {
    text-align: left;
    .card-title {
      font-size: 14px;
      color: $text-secondary;
      margin-bottom: 8px;
    }
    .card-value {
      font-size: 28px;
      font-weight: 600;
      font-family: Arial, Helvetica, sans-serif;
    }
    
    // 简易主色衍生
    .primary { color: $primary-color; }
    .success { color: #3C6370; } // 苍筤青
    .warning { color: #C19C74; } // 缃色
    .danger { color: #A0301C; }  // 深红
  }
}

.chart-row {
  margin-top: 20px;
}

.chart-card {
  height: 400px;
  display: flex;
  flex-direction: column;
  
  // Vue3 :deep 修改卡片 padding
  :deep(.el-card__body) {
    padding: 20px;
    height: 100%;
    display: flex;
    flex-direction: column;
  }
  
  .chart-header {
    font-size: 16px;
    font-weight: 500;
    color: $text-primary;
    margin-bottom: 16px;
    font-family: "Noto Serif SC", serif;
  }
  
  .chart-body {
    flex: 1;
    min-height: 0; // 为了让 echarts 正确获取高度
  }
}
</style>
