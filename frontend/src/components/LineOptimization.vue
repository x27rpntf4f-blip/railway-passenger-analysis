<template>
  <div class="line-optimization">
    <h2>线路优化</h2>
    
    <el-card style="margin-bottom: 20px;">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            placeholder="选择开始日期"
            value-format="YYYYMMDD"
          />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            placeholder="选择结束日期"
            value-format="YYYYMMDD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getLineOptimizationData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 线路负载分析 -->
    <el-card class="chart-card">
      <template #header>
        <div class="card-header">
          <span>线路负载分析</span>
        </div>
      </template>
      <div id="line-load-chart" style="height: 400px;"></div>
    </el-card>
    
    <!-- 列车负载分析 -->
    <el-card class="chart-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>列车负载分析</span>
        </div>
      </template>
      <div id="train-load-chart" style="height: 400px;"></div>
    </el-card>
    
    <!-- 线路优化建议 -->
    <el-card class="chart-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>线路优化建议</span>
        </div>
      </template>
      <el-table :data="optimizationSuggestions" style="width: 100%">
        <el-table-column prop="lineId" label="线路ID" width="100" />
        <el-table-column prop="type" label="建议类型" width="120" />
        <el-table-column prop="description" label="建议描述" />
        <el-table-column prop="priority" label="优先级" width="100">
          <template #default="scope">
            <el-tag :type="getPriorityTagType(scope.row.priority)">
              {{ scope.row.priority }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 枢纽识别 -->
    <el-card class="chart-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>枢纽识别</span>
        </div>
      </template>
      <div id="hub-stations-chart" style="height: 400px;"></div>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import api from '@/api'

export default {
  name: 'LineOptimization',
  setup() {
    const searchForm = ref({
      startDate: '',
      endDate: ''
    })
    
    const optimizationSuggestions = ref([])
    
    // 初始化搜索表单为票务数据完整范围
    const initSearchForm = () => {
      // 使用票务数据中实际存在的完整日期范围
      searchForm.value = {
        startDate: '20150101',
        endDate: '20160212'
      }
    }
    
    // 获取线路优化数据
    const getLineOptimizationData = async () => {
      try {
        // 调用API获取线路优化建议
        const suggestionsResponse = await api.get('/analysis/line-optimization/suggestions', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        })
        
        optimizationSuggestions.value = suggestionsResponse
        
        // 调用API获取线路负载分析数据
        const lineLoadResponse = await api.get('/analysis/line-optimization/line-load', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        })
        
        // 调用API获取列车负载分析数据
        const trainLoadResponse = await api.get('/analysis/line-optimization/train-load', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        })
        
        // 调用API获取枢纽站点数据
        const hubStationsResponse = await api.get('/analysis/line-optimization/hub-stations', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        })
        
        // 初始化图表
        initLineLoadChart(lineLoadResponse)
        initTrainLoadChart(trainLoadResponse)
        initHubStationsChart(hubStationsResponse)
      } catch (error) {
        console.error('获取线路优化数据失败', error)
      }
    }
    
    // 重置搜索
    const resetSearch = () => {
      initSearchForm()
      getLineOptimizationData()
    }
    
    // 获取优先级标签类型
    const getPriorityTagType = (priority) => {
      if (priority === '高') return 'danger'
      if (priority === '中') return 'warning'
      return 'info'
    }
    
    // 初始化线路负载图表
    const initLineLoadChart = (lineLoadData) => {
      const chartDom = document.getElementById('line-load-chart')
      const myChart = echarts.init(chartDom)
      
      // 处理后端返回的数据
      const categories = []
      const values = []
      
      if (lineLoadData && Array.isArray(lineLoadData)) {
        lineLoadData.forEach(item => {
          categories.push(`线路${item.lineId || 'N/A'}`)
          values.push(Math.round((item.loadRate || 0) * 100)) // 负载率转换为百分比
        })
      }
      
      const option = {
        title: {
          text: '线路负载分析'
        },
        tooltip: {
          trigger: 'axis',
          formatter: '{b}<br/>{a}: {c}%'
        },
        legend: {
          data: ['负载率']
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
          data: categories.length > 0 ? categories : ['暂无数据']
        },
        yAxis: {
          type: 'value',
          max: 100,
          name: '负载率 (%)'
        },
        series: [
          {
            name: '负载率',
            type: 'line',
            stack: '总量',
            data: values.length > 0 ? values : [0],
            itemStyle: {
              color: '#5470c6'
            },
            areaStyle: {
              opacity: 0.3
            }
          }
        ]
      }
      
      myChart.setOption(option)
    }
    
    // 初始化列车负载图表
    const initTrainLoadChart = (trainLoadData) => {
      const chartDom = document.getElementById('train-load-chart')
      const myChart = echarts.init(chartDom)
      
      // 处理后端返回的数据
      const categories = []
      const values = []
      
      if (trainLoadData && Array.isArray(trainLoadData)) {
        trainLoadData.forEach(item => {
          // 优先使用列车代码，如果没有则使用列车ID
          const trainLabel = item.trainCode ? `列车${item.trainCode}` : `列车${item.trainId || 'N/A'}`
          categories.push(trainLabel)
          values.push(Math.round((item.loadRate || 0) * 100)) // 负载率转换为百分比
        })
      }
      
      const option = {
        title: {
          text: '列车负载分析'
        },
        tooltip: {
          trigger: 'axis',
          formatter: '{b}<br/>{a}: {c}%'
        },
        legend: {
          data: ['负载率']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: categories.length > 0 ? categories : ['暂无数据']
        },
        yAxis: {
          type: 'value',
          max: 100,
          name: '负载率 (%)'
        },
        series: [
          {
            name: '负载率',
            type: 'bar',
            data: values.length > 0 ? values : [0],
            itemStyle: {
              color: '#91cc75'
            }
          }
        ]
      }
      
      myChart.setOption(option)
    }
    
    // 初始化枢纽站点图表
    const initHubStationsChart = (hubStationsData) => {
      const chartDom = document.getElementById('hub-stations-chart')
      const myChart = echarts.init(chartDom)
      
      // 处理后端返回的数据
      const pieData = []
      
      if (hubStationsData && Array.isArray(hubStationsData)) {
        const hubLevelCounts = {}
        
        hubStationsData.forEach(item => {
          const level = item.hubLevel || '一般站点'
          if (!hubLevelCounts[level]) {
            hubLevelCounts[level] = 0
          }
          hubLevelCounts[level]++
        })
        
        // 将枢纽等级统计转换为饼图数据
        for (const [level, count] of Object.entries(hubLevelCounts)) {
          pieData.push({
            value: count,
            name: level,
            itemStyle: {
              color: getHubLevelColor(level)
            }
          })
        }
      }
      
      const option = {
        title: {
          text: '枢纽站点识别'
        },
        tooltip: {
          trigger: 'item'
        },
        legend: {
          top: '5%',
          left: 'center'
        },
        series: [
          {
            name: '枢纽等级',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: true,
              formatter: '{b}\n{d}%'
            },
            labelLine: {
              show: true,
              length: 10,
              length2: 20
            },
            data: pieData.length > 0 ? pieData : [{ value: 1, name: '暂无数据', itemStyle: { color: '#aaa' } }]
          }
        ]
      }
      
      myChart.setOption(option)
    }
    
    // 根据枢纽等级获取颜色
    const getHubLevelColor = (hubLevel) => {
      if (hubLevel.includes('核心')) return '#ee6666'
      if (hubLevel.includes('重要')) return '#fac858'
      if (hubLevel.includes('一般')) return '#73c0de'
      return '#3ba272'
    }
    
    onMounted(() => {
      initSearchForm()
      getLineOptimizationData()
    })
    
    return {
      searchForm,
      optimizationSuggestions,
      getLineOptimizationData,
      resetSearch,
      getPriorityTagType
    }
  }
}
</script>

<style scoped>
.line-optimization {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.chart-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>