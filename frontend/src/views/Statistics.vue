<template>
  <div class="statistics-container">
    <div class="page-header">
      <div class="top-nav-links">
        <router-link to="/" class="back-home-link">← 返回首页</router-link>
        <router-link to="/positions" class="back-home-link">浏览职位 →</router-link>
      </div>
      <h1 class="page-title">数据统计中心</h1>
      <p class="page-subtitle">实时监控就业数据，辅助决策分析</p>
    </div>

    <!-- Overview Stat Cards -->
    <div class="overview-cards">
      <div class="stat-card" v-for="(item, index) in overviewData" :key="index"
           :style="{ animationDelay: index * 0.1 + 's' }">
        <div class="stat-icon" :style="{ backgroundColor: item.color }">
          <span>{{ item.icon }}</span>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </div>
      </div>
    </div>

    <!-- Charts Section -->
    <div class="charts-section">
      <!-- Employment Rate Pie Chart -->
      <div class="chart-card">
        <h3 class="chart-title">就业率统计</h3>
        <div class="chart-content">
          <div ref="employmentRateChart" style="width: 100%; height: 300px;"></div>
        </div>
        <div class="chart-legend">
          <span class="legend-item">就业率: {{ employmentRate.rate }}%</span>
          <span class="legend-item">已就业: {{ employmentRate.employed }}</span>
          <span class="legend-item">未就业: {{ employmentRate.unemployed }}</span>
        </div>
      </div>

      <!-- College Employment Rate Bar Chart -->
      <div class="chart-card">
        <h3 class="chart-title">学院就业率对比</h3>
        <div class="chart-content">
          <div ref="collegeChart" style="width: 100%; height: 300px;"></div>
        </div>
      </div>

      <!-- Major Employment Rate Bar Chart -->
      <div class="chart-card">
        <h3 class="chart-title">专业就业率对比</h3>
        <div class="chart-content">
          <div ref="majorChart" style="width: 100%; height: 300px;"></div>
        </div>
      </div>

      <!-- Job Type Distribution Pie Chart -->
      <div class="chart-card">
        <h3 class="chart-title">职位类型分布</h3>
        <div class="chart-content">
          <div ref="positionChart" style="width: 100%; height: 300px;"></div>
        </div>
      </div>

      <!-- Salary Distribution Pie Chart -->
      <div class="chart-card">
        <h3 class="chart-title">薪资范围分布</h3>
        <div class="chart-content">
          <div ref="salaryChart" style="width: 100%; height: 300px;"></div>
        </div>
      </div>

      <!-- Monthly Employment Trend Line Chart -->
      <div class="chart-card full-width">
        <h3 class="chart-title">月度就业趋势</h3>
        <div class="chart-content">
          <div ref="trendChart" style="width: 100%; height: 350px;"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { statisticsApi } from '@/api'

const overviewData = ref([])
const employmentRate = ref({ rate: '0', employed: 0, unemployed: 0 })

const employmentRateChart = ref(null)
const collegeChart = ref(null)
const majorChart = ref(null)
const positionChart = ref(null)
const salaryChart = ref(null)
const trendChart = ref(null)

// Fetch overall summary metrics
const fetchOverview = async () => {
  try {
    const res = await statisticsApi.getOverview()
    if (res.data.success) {
      const data = res.data.data
      overviewData.value = [
        { label: '学生总数', value: data.studentCount, icon: '👨‍🎓', color: '#4A90E2' },
        { label: '企业总数', value: data.companyCount, icon: '🏢', color: '#50E3C2' },
        { label: '职位总数', value: data.positionCount, icon: '💼', color: '#F5A623' },
        { label: '投递总数', value: data.applicationCount, icon: '📨', color: '#BD10E0' },
        { label: '已就业', value: data.employedCount, icon: '✅', color: '#7ED321' },
        { label: '待处理', value: data.pendingApplications, icon: '⏳', color: '#FF9500' }
      ]
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// Fetch employment rate chart data
const fetchEmploymentRate = async () => {
  try {
    const res = await statisticsApi.getEmploymentRate()
    if (res.data.success) {
      employmentRate.value = res.data.data

      const chart = echarts.init(employmentRateChart.value)
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          top: 'middle'
        },
        series: [
          {
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            label: {
              show: true,
              formatter: '{b}: {c}人'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 16,
                fontWeight: 'bold'
              }
            },
            data: [
              { value: employmentRate.value.employed, name: '已就业', itemStyle: { color: '#7ED321' } },
              { value: employmentRate.value.unemployed, name: '未就业', itemStyle: { color: '#FF9500' } }
            ]
          }
        ]
      }
      chart.setOption(option)
    }
  } catch (error) {
    console.error('获取就业率统计失败:', error)
  }
}

// Fetch college employment comparison data
const fetchCollegeEmployment = async () => {
  try {
    const res = await statisticsApi.getCollegeEmployment()
    if (res.data.success) {
      const data = res.data.data
      const names = data.map(item => item.name)
      const rates = data.map(item => parseFloat(item.rate))

      const chart = echarts.init(collegeChart.value)
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          },
          formatter: (params) => {
            const item = params[0]
            const original = data[item.dataIndex]
            return `${item.name}<br/>就业率: ${item.value}%<br/>总数: ${original.total}<br/>已就业: ${original.employed}`
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: names,
          axisLabel: {
            interval: 0,
            rotate: 30
          }
        },
        yAxis: {
          type: 'value',
          name: '就业率 (%)'
        },
        series: [
          {
            name: '就业率',
            type: 'bar',
            data: rates,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#83bff6' },
                { offset: 0.5, color: '#188df0' },
                { offset: 1, color: '#188df0' }
              ])
            }
          }
        ]
      }
      chart.setOption(option)
    }
  } catch (error) {
    console.error('获取学院就业率失败:', error)
  }
}

// Fetch major employment comparison data
const fetchMajorEmployment = async () => {
  try {
    const res = await statisticsApi.getMajorEmployment()
    if (res.data.success) {
      const data = res.data.data.slice(0, 10)
      const names = data.map(item => item.name)
      const rates = data.map(item => parseFloat(item.rate))

      const chart = echarts.init(majorChart.value)
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          name: '就业率 (%)'
        },
        yAxis: {
          type: 'category',
          data: names.reverse()
        },
        series: [
          {
            name: '就业率',
            type: 'bar',
            data: rates.reverse(),
            itemStyle: {
              color: new echarts.graphic.LinearGradient(1, 0, 0, 0, [
                { offset: 0, color: '#7ED321' },
                { offset: 1, color: '#50E3C2' }
              ])
            }
          }
        ]
      }
      chart.setOption(option)
    }
  } catch (error) {
    console.error('获取专业就业率失败:', error)
  }
}

// Fetch job type distribution
const fetchPositionDistribution = async () => {
  try {
    const res = await statisticsApi.getPositionDistribution()
    if (res.data.success) {
      const data = res.data.data

      const chart = echarts.init(positionChart.value)
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          top: 'middle'
        },
        series: [
          {
            type: 'pie',
            radius: '60%',
            data: data,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
      chart.setOption(option)
    }
  } catch (error) {
    console.error('获取职位分布失败:', error)
  }
}

// Fetch salary range distribution
const fetchSalaryDistribution = async () => {
  try {
    const res = await statisticsApi.getSalaryDistribution()
    if (res.data.success) {
      const data = res.data.data

      const chart = echarts.init(salaryChart.value)
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          top: 'middle'
        },
        series: [
          {
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            label: {
              show: true,
              formatter: '{b}\n{c}个'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 16,
                fontWeight: 'bold'
              }
            },
            data: data
          }
        ]
      }
      chart.setOption(option)
    }
  } catch (error) {
    console.error('获取薪资分布失败:', error)
  }
}

// Fetch monthly hiring trend
const fetchMonthlyTrend = async () => {
  try {
    const res = await statisticsApi.getMonthlyTrend()
    if (res.data.success) {
      const data = res.data.data
      const months = data.map(item => item.month)
      const counts = data.map(item => item.count)

      const chart = echarts.init(trendChart.value)
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: months
        },
        yAxis: {
          type: 'value',
          name: '就业人数'
        },
        series: [
          {
            name: '就业人数',
            type: 'line',
            data: counts,
            smooth: true,
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(74, 144, 226, 0.5)' },
                { offset: 1, color: 'rgba(74, 144, 226, 0.1)' }
              ])
            },
            itemStyle: {
              color: '#4A90E2'
            }
          }
        ]
      }
      chart.setOption(option)
    }
  } catch (error) {
    console.error('获取月度趋势失败:', error)
  }
}

const handleResize = () => {
  employmentRateChart.value && echarts.getInstanceByDom(employmentRateChart.value)?.resize()
  collegeChart.value && echarts.getInstanceByDom(collegeChart.value)?.resize()
  majorChart.value && echarts.getInstanceByDom(majorChart.value)?.resize()
  positionChart.value && echarts.getInstanceByDom(positionChart.value)?.resize()
  salaryChart.value && echarts.getInstanceByDom(salaryChart.value)?.resize()
  trendChart.value && echarts.getInstanceByDom(trendChart.value)?.resize()
}

onMounted(() => {
  fetchOverview()
  fetchEmploymentRate()
  fetchCollegeEmployment()
  fetchMajorEmployment()
  fetchPositionDistribution()
  fetchSalaryDistribution()
  fetchMonthlyTrend()

  // Resize ECharts instances on window resize
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.statistics-container {
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
}

.top-nav-links {
  display: flex;
  justify-content: space-between;
  max-width: 1200px;
  margin: 0 auto 12px;
}

.back-home-link {
  color: rgba(255, 255, 255, 0.92);
  text-decoration: none;
  background: rgba(255, 255, 255, 0.16);
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 14px;
}

.back-home-link:hover {
  background: rgba(255, 255, 255, 0.28);
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
  animation: fadeInDown 0.6s ease;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  color: white;
  margin: 0;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
}

.page-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.9);
  margin-top: 10px;
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  animation: slideInUp 0.5s ease forwards;
  opacity: 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
}

.chart-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  animation: fadeIn 0.5s ease;
}

.chart-card.full-width {
  grid-column: 1 / -1;
}

.chart-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin: 0 0 20px 0;
  padding-bottom: 10px;
  border-bottom: 2px solid #f0f0f0;
}

.chart-content {
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.legend-item {
  font-size: 14px;
  color: #666;
}

/* Animation effects */
@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Responsive design */
@media (max-width: 768px) {
  .overview-cards {
    grid-template-columns: 1fr;
  }

  .charts-section {
    grid-template-columns: 1fr;
  }

  .page-title {
    font-size: 24px;
  }
}
</style>
