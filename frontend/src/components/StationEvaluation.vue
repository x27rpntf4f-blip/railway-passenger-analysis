<template>
  <div class="station-evaluation">
    <h2>站点评估</h2>
    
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
          <el-button type="primary" @click="getStationEvaluationData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 站点繁忙度排名 -->
    <el-card class="chart-card">
      <template #header>
        <div class="card-header">
          <span>站点繁忙度排名</span>
        </div>
      </template>
      <el-table :data="busynessRanking" style="width: 100%" max-height="400">
        <el-table-column prop="rank" label="排名" width="80" />
        <el-table-column prop="stationId" label="站点ID" width="100" />
        <el-table-column prop="stationName" label="站点名称" width="150" />
        <el-table-column prop="passengerCount" label="客流量" width="120" />
        <el-table-column prop="busynessIndex" label="繁忙指数" width="120">
          <template #default="scope">
            <el-progress :percentage="scope.row.busynessIndex * 100" :show-text="false" />
            <span>{{ (scope.row.busynessIndex * 100).toFixed(1) }}%</span>
          </template>
        </el-table-column>
        <el-table-column prop="busynessLevel" label="繁忙等级" width="120">
          <template #default="scope">
            <el-tag :type="getBusynessLevelTagType(scope.row.busynessLevel)">
              {{ scope.row.busynessLevel }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 站点功能角色分析 -->
    <el-card class="chart-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>站点功能角色分析</span>
        </div>
      </template>
      <div id="station-role-chart" style="height: 400px;"></div>
    </el-card>
    
    <!-- 服务能力评估 -->
    <el-card class="chart-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>服务能力评估</span>
        </div>
      </template>
      <div id="service-capacity-chart" style="height: 400px;"></div>
    </el-card>
    
    <!-- 站点综合评估 -->
    <el-card class="chart-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>站点综合评估</span>
        </div>
      </template>
      <el-table :data="comprehensiveEvaluation" style="width: 100%" max-height="400">
        <el-table-column prop="rank" label="排名" width="80" />
        <el-table-column prop="stationId" label="站点ID" width="100" />
        <el-table-column prop="stationName" label="站点名称" width="150" />
        <el-table-column prop="comprehensiveScore" label="综合评分" width="120">
          <template #default="scope">
            <!-- 将0-1的分数转换为0-5 -->
            <el-rate
              :model-value="scope.row.comprehensiveScore * 5"
              :max="5"
              disabled
              show-score
              text-color="#ff9900"
              score-template="{value}"
            />
          </template>
        </el-table-column>
        <el-table-column prop="role" label="功能角色" width="120" />
        <el-table-column prop="serviceLevel" label="服务能力" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import api from '@/api'

export default {
  name: 'StationEvaluation',
  setup() {
    
    const searchForm = ref({
      startDate: '',
      endDate: ''
    })
    
    const busynessRanking = ref([])
    const comprehensiveEvaluation = ref([])
    
    // 初始化搜索表单为20150101-20160212
    const initSearchForm = () => {
      searchForm.value = {
        startDate: '20150101',
        endDate: '20160212'
      }
    }
    
    // 获取站点评估数据
    const getStationEvaluationData = async () => {
      try {
        // 调用实际的API获取站点评估数据
        const [busynessResponse, comprehensiveResponse, roleResponse, transferResponse, capacityResponse] = await Promise.all([
          api.get('/analysis/station-evaluation/busyness-ranking', {
            params: {
              startDate: searchForm.value.startDate || '20150101',
              endDate: searchForm.value.endDate || '20160212'
            }
          }),
          api.get('/analysis/station-evaluation/comprehensive-evaluation', {
            params: {
              startDate: searchForm.value.startDate || '20150101',
              endDate: searchForm.value.endDate || '20160212'
            }
          }),
          api.get('/analysis/station-evaluation/role-analysis', {
            params: {
              startDate: searchForm.value.startDate || '20150101',
              endDate: searchForm.value.endDate || '20160212'
            }
          }),
          api.get('/analysis/station-evaluation/transfer-efficiency', {
            params: {
              startDate: searchForm.value.startDate || '20150101',
              endDate: searchForm.value.endDate || '20160212'
            }
          }),
          api.get('/analysis/station-evaluation/service-capacity', {
            params: {
              startDate: searchForm.value.startDate || '20150101',
              endDate: searchForm.value.endDate || '20160212'
            }
          })
        ])
        
        busynessRanking.value = busynessResponse
        comprehensiveEvaluation.value = comprehensiveResponse
        
        // 初始化图表
        initStationRoleChart(roleResponse)
        initServiceCapacityChart(capacityResponse)
      } catch (error) {
        console.error('获取站点评估数据失败', error)
      }
    }
    
    // 重置搜索
    const resetSearch = () => {
      initSearchForm()
      getStationEvaluationData()
    }
    
    // 获取繁忙等级标签类型
    const getBusynessLevelTagType = (level) => {
      if (level === '非常繁忙') return 'danger'
      if (level === '繁忙') return 'warning'
      if (level === '一般') return 'info'
      return 'success'
    }
    
    // 初始化站点功能角色图表
    const initStationRoleChart = (roleData) => {
      const chartDom = document.getElementById('station-role-chart')
      const myChart = echarts.init(chartDom)
      
      // 处理角色数据
      const roleMap = {}
      if (roleData && Array.isArray(roleData)) {
        roleData.forEach(item => {
          const role = item.role
          if (roleMap[role]) {
            roleMap[role] += 1
          } else {
            roleMap[role] = 1
          }
        })
      }
      
      const pieData = Object.entries(roleMap).map(([role, count]) => {
        let color = '#73c0de' // 默认颜色
        if (role === '始发终到站') color = '#ee6666'
        if (role === '中转站') color = '#fac858'
        if (role === '通过站') color = '#73c0de'
        
        return {
          value: count,
          name: role,
          itemStyle: { color: color }
        }
      })
      
      const option = {
        title: {
          text: '站点功能角色分析'
        },
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          top: '5%',
          left: 'center'
        },
        series: [
          {
            name: '功能角色',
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
            data: pieData
          }
        ]
      }
      
      myChart.setOption(option)
    }
    
    // 初始化服务能力评估图表
    const initServiceCapacityChart = (capacityData) => {
      const chartDom = document.getElementById('service-capacity-chart')
      const myChart = echarts.init(chartDom)
      
      // 处理服务能力数据
      const serviceLevelMap = {
        '服务能力充足': [],
        '服务能力适中': [],
        '服务能力不足': []
      }
      
      const yAxisData = []
      
      if (capacityData && Array.isArray(capacityData)) {
        capacityData.forEach(item => {
          const stationName = item.stationName || '未知站点'
          const serviceLevel = item.serviceLevel
          
          yAxisData.push(stationName)
          
          // 为每个站点设置服务能力级别
          Object.keys(serviceLevelMap).forEach(level => {
            if (level === serviceLevel) {
              serviceLevelMap[level].push(1)
            } else {
              serviceLevelMap[level].push(0)
            }
          })
        })
      }
      
      const option = {
        title: {
          text: '服务能力评估'
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          },
          formatter: function(params) {
            let result = params[0].name + '<br/>'
            params.forEach(param => {
              if (param.value > 0) {
                result += param.seriesName + ': ' + (param.value > 0 ? '是' : '否') + '<br/>'
              }
            })
            return result
          }
        },
        legend: {
          data: ['服务能力充足', '服务能力适中', '服务能力不足']
        },
        grid: {
          left: '10%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          name: '服务能力状态'
        },
        yAxis: {
          type: 'category',
          data: yAxisData,
          axisLabel: {
            interval: 0,
            rotate: 0
          }
        },
        series: [
          {
            name: '服务能力充足',
            type: 'bar',
            stack: 'total',
            label: {
              show: true,
              formatter: function(params) {
                return params.value > 0 ? '充足' : ''
              }
            },
            emphasis: {
              focus: 'series'
            },
            data: serviceLevelMap['服务能力充足']
          },
          {
            name: '服务能力适中',
            type: 'bar',
            stack: 'total',
            label: {
              show: true,
              formatter: function(params) {
                return params.value > 0 ? '适中' : ''
              }
            },
            emphasis: {
              focus: 'series'
            },
            data: serviceLevelMap['服务能力适中']
          },
          {
            name: '服务能力不足',
            type: 'bar',
            stack: 'total',
            label: {
              show: true,
              formatter: function(params) {
                return params.value > 0 ? '不足' : ''
              }
            },
            emphasis: {
              focus: 'series'
            },
            data: serviceLevelMap['服务能力不足']
          }
        ]
      }
      
      myChart.setOption(option)
    }
    
    onMounted(() => {
      initSearchForm()
      getStationEvaluationData()
    })
    
    return {
      searchForm,
      busynessRanking,
      comprehensiveEvaluation,
      getStationEvaluationData,
      resetSearch,
      getBusynessLevelTagType
    }
  }
}
</script>

<style scoped>
.station-evaluation {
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