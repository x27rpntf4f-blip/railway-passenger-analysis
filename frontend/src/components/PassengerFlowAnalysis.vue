<template>
  <div class="passenger-flow-analysis">
    <h2>客流分析</h2>
    
    <!-- 搜索表单 -->
    <el-card class="search-card" style="margin-bottom: 20px;">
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
          <el-button type="primary" @click="getPassengerFlowData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 统计指标 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ kpi.totalPassengers }}</div>
              <div class="stat-label">总客流量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon">
              <i class="el-icon-trend-charts"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ kpi.avgDailyPassengers }}</div>
              <div class="stat-label">日均客流量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon">
              <i class="el-icon-caret-top" :style="{ color: kpi.growthRate >= 0 ? '#67C23A' : '#F56C6C' }"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number" :style="{ color: kpi.growthRate >= 0 ? '#67C23A' : '#F56C6C' }">{{ kpi.growthRate >= 0 ? '+' : '' }}{{ kpi.growthRate }}%</div>
              <div class="stat-label">同比增长率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon">
              <i class="el-icon-wallet"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number">¥{{ kpi.revenue }}</div>
              <div class="stat-label">总收入</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 分析模块 -->
    <el-tabs type="border-card" class="analysis-tabs">
      <!-- 旅客出行行为特征分析 -->
      <el-tab-pane label="出行行为分析">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="analysis-card">
              <div class="analysis-title">平均上客量/站</div>
              <div class="analysis-value">{{ behaviorAnalysis.avgBoardingPerStation }}</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="analysis-card">
              <div class="analysis-title">平均下客量/站</div>
              <div class="analysis-value">{{ behaviorAnalysis.avgAlightingPerStation }}</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="analysis-card">
              <div class="analysis-title">出行模式</div>
              <div class="analysis-value" :style="{ color: behaviorAnalysis.pattern.includes('出发') ? '#409EFF' : behaviorAnalysis.pattern.includes('到达') ? '#67C23A' : '#E6A23C' }">{{ behaviorAnalysis.pattern }}</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="analysis-card">
              <div class="analysis-title">上客/下客比</div>
              <div class="analysis-value">{{ behaviorAnalysis.boardingToAlightingRatio }}</div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row style="margin-top: 20px;">
          <el-col :span="24">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>出行行为分布</span>
                </div>
              </template>
              <div id="behavior-distribution-chart" style="height: 400px;"></div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
      
      <!-- 客流规律识别 -->
      <el-tab-pane label="客流规律">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="analysis-card">
              <div class="analysis-title">总客流量</div>
              <div class="analysis-value">{{ flowPatterns.totalPassengers }}</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="analysis-card">
              <div class="analysis-title">平均客流/站</div>
              <div class="analysis-value">{{ flowPatterns.averagePassengersPerStation }}</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="analysis-card">
              <div class="analysis-title">最大客流/站</div>
              <div class="analysis-value">{{ flowPatterns.maxPassengersPerStation }}</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="analysis-card">
              <div class="analysis-title">分布模式</div>
              <div class="analysis-value" :style="{ color: flowPatterns.distributionPattern.includes('集中型') ? '#F56C6C' : '#67C23A' }">{{ flowPatterns.distributionPattern }}</div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row style="margin-top: 20px;">
          <el-col :span="24">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>客流分布规律</span>
                </div>
              </template>
              <div id="flow-patterns-chart" style="height: 400px;"></div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
      
      <!-- 运营决策支持 -->
      <el-tab-pane label="运营决策">
        <el-row :gutter="20">
          <el-col :span="4">
            <el-card class="analysis-card">
              <div class="analysis-title">站点客流</div>
              <div class="analysis-value">{{ operationalData.totalStationPassengers }}</div>
            </el-card>
          </el-col>
          <el-col :span="4">
            <el-card class="analysis-card">
              <div class="analysis-title">线路客流</div>
              <div class="analysis-value">{{ operationalData.totalLinePassengers }}</div>
            </el-card>
          </el-col>
          <el-col :span="4">
            <el-card class="analysis-card">
              <div class="analysis-title">列车客流</div>
              <div class="analysis-value">{{ operationalData.totalTrainPassengers }}</div>
            </el-card>
          </el-col>
          <el-col :span="4">
            <el-card class="analysis-card">
              <div class="analysis-title">站点数量</div>
              <div class="analysis-value">{{ operationalData.stationsCount }}</div>
            </el-card>
          </el-col>
          <el-col :span="4">
            <el-card class="analysis-card">
              <div class="analysis-title">线路数量</div>
              <div class="analysis-value">{{ operationalData.linesCount }}</div>
            </el-card>
          </el-col>
          <el-col :span="4">
            <el-card class="analysis-card">
              <div class="analysis-title">运营重点</div>
              <div class="analysis-value" :style="{ color: operationalData.focusArea.includes('站点') ? '#409EFF' : '#E6A23C' }">{{ operationalData.focusArea }}</div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row style="margin-top: 20px;">
          <el-col :span="24">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>运营决策分析</span>
                </div>
              </template>
              <div id="operational-chart" style="height: 400px;"></div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
      
      <!-- 综合数据 -->
      <el-tab-pane label="综合数据">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>客流量趋势 - 真实数据与预测数据</span>
                </div>
              </template>
              <div id="passenger-trend-chart" style="height: 400px;"></div>
            </el-card>
          </el-col>
        </el-row>
                
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card class="data-card">
              <template #header>
                <div class="card-header">
                  <span>站点客流量排名</span>
                </div>
              </template>
              <div id="station-ranking-chart" style="height: 300px;"></div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="data-card">
              <template #header>
                <div class="card-header">
                  <span>列车客流量分布</span>
                </div>
              </template>
              <div id="train-distribution-chart" style="height: 300px;"></div>
            </el-card>
          </el-col>
        </el-row>
                
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card class="data-card">
              <template #header>
                <div class="card-header">
                  <span>线路客流量分布</span>
                </div>
              </template>
              <div class="data-content">
                <div v-for="(item, index) in lineDistributionData" :key="index" class="data-item">
                  <span class="data-label">{{ item.lineName }}:</span>
                  <span class="data-value">{{ item.passengerCount }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <!-- 占位用，保持布局平衡 -->
            <el-card class="data-card" style="visibility: hidden; height: 0; padding: 0; margin: 0; border: none;">
              <div class="data-content">
              </div>
            </el-card>
          </el-col>
        </el-row>
            
        <el-row style="margin-top: 20px;">
          <el-col :span="24">
            <el-card class="data-card">
              <template #header>
                <div class="card-header">
                  <span>OD客流分析</span>
                </div>
              </template>
              <div class="data-content">
                <div v-for="(item, index) in odFlowData" :key="index" class="data-item">
                  <span class="data-label">{{ item.origin }} → {{ item.destination }}:</span>
                  <span class="data-value">{{ item.passengerCount }} 人次</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
      
      <!-- 时空分布分析 -->
      <el-tab-pane label="时空分析">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="analysis-card">
              <template #header>
                <div class="card-header">
                  <span>时间分布分析</span>
                </div>
              </template>
              <div class="time-analysis">
                <div class="analysis-item">
                  <div class="analysis-title">高峰时段</div>
                  <div class="analysis-value">{{ timeDistribution.peakHours.join(', ') }}</div>
                </div>
                <div class="analysis-item">
                  <div class="analysis-title">高峰日期</div>
                  <div class="analysis-value">{{ timeDistribution.peakDays.join(', ') }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="analysis-card">
              <template #header>
                <div class="card-header">
                  <span>空间分布分析</span>
                </div>
              </template>
              <div class="space-analysis">
                <div class="analysis-item">
                  <div class="analysis-title">热门路线</div>
                  <div class="analysis-value">{{ spaceDistribution.topRoutes.join(', ') }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card class="data-card">
              <template #header>
                <div class="card-header">
                  <span>小时客流分布</span>
                </div>
              </template>
              <div class="data-content">
                <div v-for="(value, hour, index) in timeDistribution.hourlyDistribution" :key="index" class="data-item">
                  <span class="data-label">{{ hour }}时:</span>
                  <span class="data-value">{{ value }} 人次</span>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="data-card">
              <template #header>
                <div class="card-header">
                  <span>OD客流分析</span>
                </div>
              </template>
              <div class="data-content">
                <div v-for="(item, index) in spaceDistribution.odFlows" :key="index" class="data-item">
                  <span class="data-label">{{ item.origin }} → {{ item.destination }}:</span>
                  <span class="data-value">{{ item.passengerCount }} 人次</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import { ref, onMounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import api from '@/api'

export default {
  name: 'PassengerFlowAnalysis',
  setup() {
    const searchForm = ref({
      startDate: '',
      endDate: ''
    })
    
    const kpi = ref({
      totalPassengers: 0,
      avgDailyPassengers: 0,
      growthRate: 0,
      revenue: 0
    })
    
    const behaviorAnalysis = ref({
      avgBoardingPerStation: 0,
      avgAlightingPerStation: 0,
      totalBoardingCount: 0,
      totalAlightingCount: 0,
      boardingToAlightingRatio: 0,
      pattern: '',
      behaviorDistribution: []
    })
    
    const flowPatterns = ref({
      totalPassengers: 0,
      averagePassengersPerStation: 0,
      maxPassengersPerStation: 0,
      minPassengersPerStation: 0,
      distributionPattern: '',
      timeRange: '',
      analysisPeriod: ''
    })
    
    const operationalData = ref({
      totalStationPassengers: 0,
      totalLinePassengers: 0,
      totalTrainPassengers: 0,
      stationsCount: 0,
      linesCount: 0,
      trainsCount: 0,
      avgPassengersPerStation: 0,
      avgPassengersPerTrain: 0,
      focusArea: ''
    })
    
    const timeDistribution = ref({
      peakHours: [],
      peakDays: [],
      hourlyDistribution: {},
      dailyDistribution: {},
      startDate: '',
      endDate: ''
    })
    
    const spaceDistribution = ref({
      topRoutes: [],
      odFlows: [],
      startDate: '',
      endDate: ''
    })
    
    const passengerTrendData = ref([])
    const stationRankingData = ref([])
    const lineDistributionData = ref([])
    const trainDistributionData = ref([])
    const odFlowData = ref([])
    
    // 初始化搜索表单为数据库中存在的日期范围
    const initSearchForm = () => {
      // 数据库中票务数据的日期范围是20150101到20160212
      const startDate = '20150101'
      const endDate = '20160212'  // 使用完整的数据日期范围
      
      searchForm.value = {
        startDate,
        endDate
      }
    }
    
    // 初始化并获取所有分析数据
    const initAndLoadData = async () => {
      initSearchForm();
      await getPassengerFlowData();
      await getAllAnalysisData();
    }
    
    // 获取客流数据
    const getPassengerFlowData = async () => {
      try {
        // 调用实际的API获取基于日期范围的客流数据
        const response = await api.get('/analysis/passenger-flow/weekly', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        })
        
        // 将返回的数据转换为KPI格式
        kpi.value = {
          totalPassengers: response.totalPassengers || 0,
          avgDailyPassengers: Math.round((response.totalPassengers || 0) / 7), // 假设是7天的平均值
          growthRate: response.growthRate || 0,
          revenue: response.revenue ? Math.round(response.revenue) : 0
        };
        
        // 获取并填充综合数据
        await loadPassengerTrendData();
        await loadStationRankingData();
        await loadLineDistributionData();
        await loadTrainDistributionData();
        await loadODFlowData();
        
        // 同时获取所有分析数据
        await getAllAnalysisData();
      } catch (error) {
        ElMessage.error('获取客流数据失败')
        console.error('API Error:', error);
      }
    }
    
    // 重置搜索
    const resetSearch = () => {
      initSearchForm()
      getPassengerFlowData()
    }
    
    // 加载客流量趋势数据（真实数据+预测数据）
    const loadPassengerTrendData = async () => {
      try {
        const response = await api.get('/passenger-flow/trend-with-prediction', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        });
        
        if (response.success) {
          // 初始化客流趋势图表
          initPassengerTrendChart(
            response.actualDates || [], 
            response.actualData || [], 
            response.predictionDates || [], 
            response.predictionData || []
          );
        } else {
          console.error('获取客流趋势数据失败:', response.message);
          // 使用默认数据初始化图表
          const defaultDates = ['20150101', '20150102', '20150103', '20150104', '20150105', '20150106', '20150107'];
          const defaultData = [1200, 1320, 1010, 1340, 900, 2300, 2100];
          const defaultPredDates = ['20150108', '20150109', '20150110', '20150111', '20150112', '20150113', '20150114'];
          const defaultPredData = [1100, 1250, 1050, 1400, 950, 2200, 2000];
          initPassengerTrendChart(defaultDates, defaultData, defaultPredDates, defaultPredData);
        }
      } catch (error) {
        console.error('获取客流量趋势数据失败:', error);
        // 使用默认数据初始化图表
        const defaultDates = ['20150101', '20150102', '20150103', '20150104', '20150105', '20150106', '20150107'];
        const defaultData = [1200, 1320, 1010, 1340, 900, 2300, 2100];
        const defaultPredDates = ['20150108', '20150109', '20150110', '20150111', '20150112', '20150113', '20150114'];
        const defaultPredData = [1100, 1250, 1050, 1400, 950, 2200, 2000];
        initPassengerTrendChart(defaultDates, defaultData, defaultPredDates, defaultPredData);
      }
    };
    
    // 初始化客流趋势图表（真实数据+预测数据）
    const initPassengerTrendChart = async (actualDates, actualData, predictionDates, predictionData) => {
      await nextTick();
      const chartDom = document.getElementById('passenger-trend-chart');
      if (chartDom) {
        // 如果图表实例已存在，先销毁
        if (passengerTrendChart) {
          passengerTrendChart.dispose();
        }
        
        passengerTrendChart = echarts.init(chartDom);
        
        // 合并日期用于X轴
        const allDates = [...actualDates, ...predictionDates];
        
        // 为预测数据创建对应的日期位置（使用空白标记真实数据部分）
        const actualSeriesData = [...actualData, ...Array(predictionData.length).fill('-')];
        const predictionSeriesData = [...Array(actualDates.length).fill('-'), ...predictionData];
        
        const option = {
          title: {
            text: '客流量趋势分析',
            subtext: '真实数据与预测数据对比',
            left: 'center'
          },
          tooltip: {
            trigger: 'axis',
            formatter: function(params) {
              let result = params[0].axisValue + '<br/>';
              params.forEach(param => {
                if (param.value !== '-') {
                  result += param.seriesName + ': ' + param.value + ' 人次<br/>';
                }
              });
              return result;
            }
          },
          legend: {
            data: ['真实客流量', '预测客流量'],
            top: '10%'
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            top: '20%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            data: allDates.map(date => {
              // 将yyyyMMdd格式转换为更易读的格式
              if (date && date.length === 8) {
                return date.substring(0, 4) + '-' + date.substring(4, 6) + '-' + date.substring(6, 8);
              }
              return date;
            }),
            show: false  // 隐藏x轴
          },
          yAxis: {
            type: 'value',
            name: '客流量(人次)'
          },
          series: [
            {
              name: '真实客流量',
              type: 'line',
              data: actualSeriesData,
              smooth: true,
              lineStyle: {
                color: '#5470c6',
                type: 'solid'
              },
              itemStyle: {
                color: '#5470c6'
              },
              showSymbol: true
            },
            {
              name: '预测客流量',
              type: 'line',
              data: predictionSeriesData,
              smooth: true,
              lineStyle: {
                color: '#ee6666',
                type: 'dashed'  // 虚线表示预测
              },
              itemStyle: {
                color: '#ee6666'
              },
              showSymbol: true
            }
          ]
        };
        
        passengerTrendChart.setOption(option, true); // 使用true参数表示替换整个option
        
        // 添加响应式调整
        window.addEventListener('resize', () => {
          if (passengerTrendChart) {
            passengerTrendChart.resize();
          }
        });
      }
    };
    
    // 加载站点排名数据
    const loadStationRankingData = async () => {
      try {
        const response = await api.get('/analysis/passenger-flow/stations/top', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107',
            topN: 10
          }
        });
        
        stationRankingData.value = response.map(item => ({
          stationName: item.stationName || item.name || '未知站点',
          passengerCount: item.passengerCount || item.passengerVolume || 0
        }));
        
        // 更新图表
        await nextTick();
        setTimeout(() => {
          initStationRankingChart();
        }, 50);
      } catch (error) {
        console.error('获取站点排名数据失败:', error);
        stationRankingData.value = [];
      }
    };
    
    // 加载线路分布数据
    const loadLineDistributionData = async () => {
      try {
        const response = await api.get('/analysis/passenger-flow/lines/top', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107',
            topN: 10
          }
        });
        
        lineDistributionData.value = response.map(item => ({
          lineName: item.lineName || item.name || '未知线路',
          passengerCount: item.passengerCount || 0
        }));
      } catch (error) {
        console.error('获取线路分布数据失败:', error);
        lineDistributionData.value = [];
      }
    };
    
    // 加载列车分布数据
    const loadTrainDistributionData = async () => {
      try {
        const response = await api.get('/analysis/passenger-flow/trains/top', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107',
            topN: 15
          }
        });
        
        trainDistributionData.value = response.map(item => ({
          trainName: item.trainCode || item.trainName || item.trainId || '未知列车',
          boardingCount: item.boardingCount || item.passengerCount || 0,
          alightingCount: item.alightingCount || 0
        }));
        
        // 更新图表
        await nextTick();
        setTimeout(() => {
          initTrainDistributionChart();
        }, 50);
      } catch (error) {
        console.error('获取列车分布数据失败:', error);
        trainDistributionData.value = [];
      }
    };
    
    // 加载OD客流数据
    const loadODFlowData = async () => {
      try {
        const response = await api.get('/analysis/passenger-flow/od-flow', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        });
        
        odFlowData.value = response.map(item => ({
          origin: item.origin || '未知起点',
          destination: item.destination || '未知终点',
          passengerCount: item.passengerCount || 0
        }));
      } catch (error) {
        console.error('获取OD客流数据失败:', error);
        odFlowData.value = [];
      }
    };
    
    // 监听日期变化并更新数据
    watch(() => [searchForm.value.startDate, searchForm.value.endDate], async () => {
      if (searchForm.value.startDate && searchForm.value.endDate) {
        await getPassengerFlowData();
      }
    });
    
    // 获取旅客出行行为特征分析
    const getBehaviorAnalysis = async () => {
      try {
        const response = await api.get('/analysis/passenger-flow/behavior-analysis', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        });
        
        behaviorAnalysis.value = response;
        
        // 更新出行行为分布图表
        updateBehaviorDistributionChart();
      } catch (error) {
        ElMessage.error('获取旅客出行行为特征分析数据失败');
        console.error('Behavior Analysis Error:', error);
      }
    };
    
    // 获取客流规律识别
    const getFlowPatterns = async () => {
      try {
        const response = await api.get('/analysis/passenger-flow/flow-patterns', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        });
        
        flowPatterns.value = response;
        
        // 更新客流分布规律图表
        updateFlowPatternsChart();
      } catch (error) {
        ElMessage.error('获取客流规律识别数据失败');
        console.error('Flow Patterns Error:', error);
      }
    };
    
    // 获取运营决策支持数据
    const getOperationalData = async () => {
      try {
        const response = await api.get('/analysis/passenger-flow/operational-data', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        });
        
        operationalData.value = response;
        
        // 更新运营决策分析图表
        updateOperationalChart();
      } catch (error) {
        ElMessage.error('获取运营决策支持数据失败');
        console.error('Operational Data Error:', error);
      }
    };
    
    // 获取所有分析数据
    const getAllAnalysisData = async () => {
      await getBehaviorAnalysis();
      await getFlowPatterns();
      await getOperationalData();
      await getTimeDistributionAnalysis();
      await getSpaceDistributionAnalysis();
    }
            
    // 获取时间分布分析
    const getTimeDistributionAnalysis = async () => {
      try {
        const response = await api.get('/analysis/passenger-flow/time-distribution', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        });
                
        timeDistribution.value = response;
      } catch (error) {
        ElMessage.error('获取时间分布分析数据失败');
        console.error('Time Distribution Error:', error);
      }
    };
            
    // 获取空间分布分析
    const getSpaceDistributionAnalysis = async () => {
      try {
        const response = await api.get('/analysis/passenger-flow/space-distribution', {
          params: {
            startDate: searchForm.value.startDate || '20150101',
            endDate: searchForm.value.endDate || '20150107'
          }
        });
        
        spaceDistribution.value = response;
      } catch (error) {
        ElMessage.error('获取空间分布分析数据失败');
        console.error('Space Distribution Error:', error);
      }
    }
    
    // 初始化出行行为分布图表
    const initBehaviorDistributionChart = () => {
      const chartDom = document.getElementById('behavior-distribution-chart');
      if (chartDom) {
        try {
          // 如果图表实例已存在，先销毁
          if (behaviorDistributionChart) {
            behaviorDistributionChart.dispose();
          }
          
          behaviorDistributionChart = echarts.init(chartDom);
          
          const option = {
            title: {
              text: '出行行为分布',
              left: 'center'
            },
            tooltip: {
              trigger: 'item',
              formatter: '{a} <br/>{b}: {c} ({d}%)'
            },
            legend: {
              orient: 'vertical',
              left: 'left'
            },
            series: [{
              name: '出行行为',
              type: 'pie',
              radius: '50%',
              data: [],
              emphasis: {
                itemStyle: {
                  shadowBlur: 10,
                  shadowOffsetX: 0,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              }
            }]
          };
          
          behaviorDistributionChart.setOption(option);
          
          // 更新状态
          chartStatus.value.behaviorDistribution.initialized = true;
          chartStatus.value.behaviorDistribution.error = null;
          
          return behaviorDistributionChart;
        } catch (error) {
          console.error('初始化出行行为分布图表失败:', error);
          chartStatus.value.behaviorDistribution.initialized = false;
          chartStatus.value.behaviorDistribution.error = error.message;
          return null;
        }
      }
      chartStatus.value.behaviorDistribution.initialized = false;
      chartStatus.value.behaviorDistribution.error = 'DOM元素未找到';
      return null;
    };
    
    // 更新出行行为分布图表
    const updateBehaviorDistributionChart = () => {
      const chartDom = document.getElementById('behavior-distribution-chart');
      if (chartDom && behaviorAnalysis.value.behaviorDistribution && behaviorAnalysis.value.behaviorDistribution.length > 0) {
        // 确保图表实例存在
        if (!behaviorDistributionChart) {
          behaviorDistributionChart = echarts.getInstanceByDom(chartDom) || echarts.init(chartDom);
        }
        
        // 计算总数用于百分比
        const total = behaviorAnalysis.value.behaviorDistribution.reduce((sum, item) => sum + (item.value || 0), 0);
        
        const chartData = behaviorAnalysis.value.behaviorDistribution.map(item => ({
          name: item.name,
          value: item.value
        }));

        const option = {
          title: {
            text: '出行行为分布',
            left: 'center'
          },
          tooltip: {
            trigger: 'item',
            formatter: '{a} <br/>{b}: {c} ({d}%)'
          },
          legend: {
            orient: 'vertical',
            left: 'left'
          },
          series: [{
            name: '出行行为',
            type: 'pie',
            radius: ['40%', '70%'], // 环形图
            data: chartData,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }]
        };
        
        behaviorDistributionChart.setOption(option);
      }
    };
    
    // 定义图表实例变量和状态
    let flowPatternsChart = null;
    let operationalChart = null;
    let behaviorDistributionChart = null;
    let passengerTrendChart = null;
    
    // 图表状态管理
    const chartStatus = ref({
      flowPatterns: { initialized: false, error: null },
      operational: { initialized: false, error: null },
      behaviorDistribution: { initialized: false, error: null }
    });
    
    // 初始化客流分布规律图表
    const initFlowPatternsChart = () => {
      const chartDom = document.getElementById('flow-patterns-chart');
      if (chartDom) {
        try {
          // 如果图表实例已存在，先销毁
          if (flowPatternsChart) {
            flowPatternsChart.dispose();
          }
          
          flowPatternsChart = echarts.init(chartDom);
          
          const option = {
            title: {
              text: '客流分布规律',
              left: 'center'
            },
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow'
              }
            },
            legend: {
              data: ['客流量']
            },
            xAxis: {
              type: 'category',
              data: ['总客流量', '平均客流/站', '最大客流/站', '最小客流/站']
            },
            yAxis: {
              type: 'value'
            },
            series: [{
              name: '客流量',
              type: 'bar',
              data: [0, 0, 0, 0]
            }]
          };
          
          flowPatternsChart.setOption(option);
          
          // 更新状态
          chartStatus.value.flowPatterns.initialized = true;
          chartStatus.value.flowPatterns.error = null;
          
          return flowPatternsChart;
        } catch (error) {
          console.error('初始化客流分布规律图表失败:', error);
          chartStatus.value.flowPatterns.initialized = false;
          chartStatus.value.flowPatterns.error = error.message;
          return null;
        }
      }
      chartStatus.value.flowPatterns.initialized = false;
      chartStatus.value.flowPatterns.error = 'DOM元素未找到';
      return null;
    };
    
    // 更新客流分布规律图表
    const updateFlowPatternsChart = async () => {
      // 等待DOM更新完成
      await nextTick();
      
      const chartDom = document.getElementById('flow-patterns-chart');
      if (chartDom) {
        try {
          // 确保图表实例存在
          if (!flowPatternsChart) {
            flowPatternsChart = echarts.getInstanceByDom(chartDom) || echarts.init(chartDom);
          }
          
          const option = {
            title: {
              text: '客流分布规律',
              left: 'center'
            },
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow'
              },
              formatter: '{a} <br/>{b}: {c}'
            },
            legend: {
              data: ['客流量']
            },
            xAxis: {
              type: 'category',
              data: ['总客流量', '平均客流/站', '最大客流/站', '最小客流/站']
            },
            yAxis: {
              type: 'value'
            },
            series: [{
              name: '客流量',
              type: 'bar',
              data: [
                flowPatterns.value.totalPassengers || 0,
                flowPatterns.value.averagePassengersPerStation || 0,
                flowPatterns.value.maxPassengersPerStation || 0,
                flowPatterns.value.minPassengersPerStation || 0
              ],
              itemStyle: {
                color: '#5470c6'
              }
            }]
          };
          
          flowPatternsChart.setOption(option, { notMerge: false, lazyUpdate: true });
        } catch (error) {
          console.error('更新客流分布规律图表失败:', error);
        }
      }
    };
    
    // 初始化运营决策分析图表
    const initOperationalChart = () => {
      const chartDom = document.getElementById('operational-chart');
      if (chartDom) {
        try {
          // 如果图表实例已存在，先销毁
          if (operationalChart) {
            operationalChart.dispose();
          }
          
          operationalChart = echarts.init(chartDom);
          
          const option = {
            title: {
              text: '运营决策分析',
              left: 'center'
            },
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow'
              }
            },
            legend: {
              data: ['客流量']
            },
            grid: {
              left: '3%',
              right: '4%',
              bottom: '3%',
              containLabel: true
            },
            xAxis: [
              {
                type: 'category',
                data: ['站点客流', '线路客流', '列车客流', '站点数量', '线路数量', '平均客流/站'],
                axisTick: {
                  alignWithLabel: true
                }
              }
            ],
            yAxis: [
              {
                type: 'value'
              }
            ],
            series: [
              {
                name: '客流量',
                type: 'bar',
                barWidth: '60%',
                data: [0, 0, 0, 0, 0, 0]
              }
            ]
          };
          
          operationalChart.setOption(option);
          
          // 更新状态
          chartStatus.value.operational.initialized = true;
          chartStatus.value.operational.error = null;
          
          return operationalChart;
        } catch (error) {
          console.error('初始化运营决策分析图表失败:', error);
          chartStatus.value.operational.initialized = false;
          chartStatus.value.operational.error = error.message;
          return null;
        }
      }
      chartStatus.value.operational.initialized = false;
      chartStatus.value.operational.error = 'DOM元素未找到';
      return null;
    };
    
    // 更新运营决策分析图表
    const updateOperationalChart = async () => {
      // 等待DOM更新完成
      await nextTick();
      
      const chartDom = document.getElementById('operational-chart');
      if (chartDom) {
        try {
          // 确保图表实例存在
          if (!operationalChart) {
            operationalChart = echarts.getInstanceByDom(chartDom) || echarts.init(chartDom);
          }
          
          const option = {
            title: {
              text: '运营决策分析',
              left: 'center'
            },
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow'
              },
              formatter: '{a} <br/>{b}: {c}'
            },
            legend: {
              data: ['客流量']
            },
            grid: {
              left: '3%',
              right: '4%',
              bottom: '3%',
              containLabel: true
            },
            xAxis: [
              {
                type: 'category',
                data: ['站点客流', '线路客流', '列车客流', '站点数量', '线路数量', '平均客流/站'],
                axisTick: {
                  alignWithLabel: true
                }
              }
            ],
            yAxis: [
              {
                type: 'value'
              }
            ],
            series: [
              {
                name: '客流量',
                type: 'bar',
                barWidth: '60%',
                data: [
                  operationalData.value.totalStationPassengers || 0,
                  operationalData.value.totalLinePassengers || 0,
                  operationalData.value.totalTrainPassengers || 0,
                  operationalData.value.stationsCount || 0,
                  operationalData.value.linesCount || 0,
                  operationalData.value.avgPassengersPerStation || 0
                ],
                itemStyle: {
                  color: '#91cc75'
                }
              }
            ]
          };
          
          operationalChart.setOption(option, { notMerge: false, lazyUpdate: true });
        } catch (error) {
          console.error('更新运营决策分析图表失败:', error);
        }
      }
    };
    
    // 初始化站点客流量排名图表
    const initStationRankingChart = () => {
      nextTick().then(() => {
        const chartDom = document.getElementById('station-ranking-chart');
        if (chartDom) {
          // 销毁已存在的图表实例
          if (window.stationRankingChart) {
            window.stationRankingChart.dispose();
          }
          
          window.stationRankingChart = echarts.init(chartDom);
          
          // 准备图表数据，只显示客流量最高的前15个站点
          const sortedData = [...stationRankingData.value].sort((a, b) => b.passengerCount - a.passengerCount);
          const topData = sortedData.slice(0, 15);
          
          const names = topData.map(item => item.stationName);
          const values = topData.map(item => item.passengerCount);
          
          const option = {
            title: {
              text: '站点客流量排名',
              left: 'center',
              textStyle: {
                fontSize: 16,
                fontWeight: 'bold'
              },
              top: '5%'
            },
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow'
              },
              backgroundColor: 'rgba(0,0,0,0.8)',
              borderColor: '#1890ff',
              textStyle: {
                color: '#fff',
                fontSize: 12
              },
              formatter: '{b}: {c} 人次'
            },
            grid: {
              left: '15%',
              right: '8%',
              bottom: '5%',
              top: '20%',
              containLabel: true
            },
            xAxis: {
              type: 'value',
              boundaryGap: [0, 0.01],
              axisLabel: {
                fontSize: 11
              },
              splitLine: {
                lineStyle: {
                  color: '#e0e0e0'
                }
              }
            },
            yAxis: {
              type: 'category',
              data: names,
              axisLabel: {
                fontSize: 11,
                interval: 0,
                rotate: 0
              },
              axisLine: {
                lineStyle: {
                  color: '#333'
                }
              }
            },
            series: [{
              name: '客流量',
              type: 'bar',
              data: values,
              label: {
                show: true,
                position: 'right',
                fontSize: 10,
                color: '#333'
              },
              itemStyle: {
                color: function(params) {
                  // 计算颜色深度，排名越高的（索引越小）颜色越深
                  const maxIndex = 14; // 因为只显示前15个，索引从0到14
                  const index = params.dataIndex;
                  // 计算颜色深度，索引越小（排名越高）颜色越深
                  const colorValue = Math.floor(50 + (maxIndex - index) * (205/ maxIndex)); // RGB值从50到255
                  const colorHex = Math.min(255, colorValue).toString(16).padStart(2, '0');
                  return `#${colorHex}69${colorHex}`; // 使用紫色系，随排名加深
                }
              },
              emphasis: {
                itemStyle: {
                  opacity: 0.9
                }
              }
            }]
          };
          
          window.stationRankingChart.setOption(option);
        }
      });
    };
    
    // 初始化列车客流量分布图表
    const initTrainDistributionChart = () => {
      nextTick().then(() => {
        const chartDom = document.getElementById('train-distribution-chart');
        if (chartDom) {
          // 销毁已存在的图表实例
          if (window.trainDistributionChart) {
            window.trainDistributionChart.dispose();
          }
          
          window.trainDistributionChart = echarts.init(chartDom);
          
          // 准备图表数据，只显示客流量最高的前15个列车
          const sortedData = [...trainDistributionData.value].sort((a, b) => (b.boardingCount + b.alightingCount) - (a.boardingCount + a.alightingCount));
          const topData = sortedData.slice(0, 15);
          
          const names = topData.map(item => item.trainName);
          const boardingValues = topData.map(item => item.boardingCount);
          const alightingValues = topData.map(item => item.alightingCount);
          
          const option = {
            title: {
              text: '列车客流量分布',
              left: 'center',
              textStyle: {
                fontSize: 16,
                fontWeight: 'bold'
              },
              top: '5%'
            },
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow'
              },
              backgroundColor: 'rgba(0,0,0,0.8)',
              borderColor: '#1890ff',
              textStyle: {
                color: '#fff',
                fontSize: 12
              },
              formatter: function(params) {
                let result = params[0].axisValue + '<br/>';
                params.forEach(param => {
                  result += param.seriesName + ': ' + param.value + ' 人次<br/>';
                });
                return result;
              }
            },
            legend: {
              data: ['上客量', '下客量'],
              top: '15%',
              textStyle: {
                fontSize: 12
              }
            },
            grid: {
              left: '15%',
              right: '8%',
              bottom: '5%',
              top: '25%',
              containLabel: true
            },
            xAxis: {
              type: 'value',
              axisLabel: {
                fontSize: 11
              },
              splitLine: {
                lineStyle: {
                  color: '#e0e0e0'
                }
              }
            },
            yAxis: {
              type: 'category',
              data: names,
              axisLabel: {
                fontSize: 11,
                interval: 0,
                rotate: 0
              },
              axisLine: {
                lineStyle: {
                  color: '#333'
                }
              }
            },
            series: [
              {
                name: '上客量',
                type: 'bar',
                stack: '总量',
                label: {
                  show: true,
                  position: 'inside',
                  fontSize: 10,
                  color: '#fff'
                },
                emphasis: {
                  focus: 'series',
                  itemStyle: {
                    opacity: 0.9
                  }
                },
                data: boardingValues,
                itemStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                    { offset: 0, color: '#89C4F4' },
                    { offset: 1, color: '#61B8FF' }
                  ])
                }
              },
              {
                name: '下客量',
                type: 'bar',
                stack: '总量',
                label: {
                  show: true,
                  position: 'inside',
                  fontSize: 10,
                  color: '#fff'
                },
                emphasis: {
                  focus: 'series',
                  itemStyle: {
                    opacity: 0.9
                  }
                },
                data: alightingValues,
                itemStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                    { offset: 0, color: '#F7981F' },
                    { offset: 1, color: '#F7981F' }
                  ])
                }
              }
            ]
          };
          
          window.trainDistributionChart.setOption(option);
        }
      });
    };
    
    onMounted(async () => {
      await initAndLoadData()
      
      // 确保DOM完全渲染后初始化所有图表
      await nextTick();
      initBehaviorDistributionChart();
      initFlowPatternsChart();
      initOperationalChart();
      
      // 初始化站点排名和列车分布图表
      initStationRankingChart();
      initTrainDistributionChart();
      
      // 延迟更新图表数据，确保图表实例已创建
      setTimeout(() => {
        updateBehaviorDistributionChart();
        updateFlowPatternsChart();
        updateOperationalChart();
        // 更新站点排名和列车分布图表
        initStationRankingChart();
        initTrainDistributionChart();
      }, 100);
    })
    
    return {
      searchForm,
      kpi,
      behaviorAnalysis,
      flowPatterns,
      operationalData,
      timeDistribution,
      spaceDistribution,
      passengerTrendData,
      stationRankingData,
      lineDistributionData,
      trainDistributionData,
      odFlowData,
      getPassengerFlowData,
      resetSearch,
      getBehaviorAnalysis,
      getFlowPatterns,
      getOperationalData,
      getTimeDistributionAnalysis,
      getSpaceDistributionAnalysis,
      getAllAnalysisData,
      initAndLoadData,
      loadPassengerTrendData,
      loadStationRankingData,
      loadLineDistributionData,
      loadTrainDistributionData,
      loadODFlowData
    }
  }
}
</script>

<style scoped>
.passenger-flow-analysis {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.kpi-card {
  text-align: center;
}

.kpi-item {
  padding: 20px 0;
}

.kpi-number {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.kpi-label {
  font-size: 14px;
  color: #606266;
}

.chart-card {
  margin-bottom: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.stat-card {
  height: 100px;
}

.stat-item {
  display: flex;
  align-items: center;
}

.stat-icon {
  font-size: 24px;
  margin-right: 15px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 50%;
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.analysis-card {
  text-align: center;
  padding: 20px 10px;
}

.analysis-title {
  font-size: 12px;
  color: #909399;
  margin-bottom: 5px;
}

.analysis-value {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.analysis-tabs {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.data-card {
  margin-bottom: 20px;
}

.data-content {
  max-height: 300px;
  overflow-y: auto;
}

.data-item {
  display: flex;
  justify-content: space-between;
  padding: 5px 0;
  border-bottom: 1px solid #eee;
}

.data-item:last-child {
  border-bottom: none;
}

.data-label {
  font-weight: bold;
  color: #606266;
}

.data-value {
  color: #303133;
  font-weight: 500;
}
</style>