<template>
  <div class="dashboard">
    <h2>数据总览</h2>
    
    <!-- 时间和线路筛选器 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="选择日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          @change="onDateChange"
        >
        </el-date-picker>
      </el-col>
      <el-col :span="6">
        <el-select
          v-model="selectedLine"
          placeholder="选择线路"
          :disabled="!selectedDate || lines.length === 0"
          @change="onLineChange"
          style="width: 100%;"
        >
          <el-option label="全部线路" value="all"></el-option>
          <el-option
            v-for="line in lines"
            :key="line.id"
            :label="line.name"
            :value="line.id"
          ></el-option>
        </el-select>
      </el-col>
    </el-row>

    <!-- 指标卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px;" v-if="selectedDate && selectedLine">
      <el-col :span="6">
        <div class="kpi-card">
          <div class="kpi-title">当日总客流</div>
          <div class="kpi-value">{{ summaryData.totalPassengers }}</div>
          <div class="kpi-desc">人次</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="kpi-card">
          <div class="kpi-title">最繁忙线路</div>
          <div class="kpi-value">{{ summaryData.busiestLine }}</div>
          <div class="kpi-desc">线路</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="kpi-card">
          <div class="kpi-title">最热门站点</div>
          <div class="kpi-value">{{ summaryData.hottestStation }}</div>
          <div class="kpi-desc">站点</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="kpi-card">
          <div class="kpi-title">平均客流</div>
          <div class="kpi-value">{{ summaryData.avgPassengers }}</div>
          <div class="kpi-desc">人次/小时</div>
        </div>
      </el-col>
    </el-row>

    <!-- 地图可视化区域 -->
    <el-row :gutter="20" v-if="selectedDate && selectedLine">
      <el-col :span="24">
        <div class="map-container">
          <h3>线路站点客流密度热力图</h3>
          <div ref="mapContainer" class="map"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" v-if="selectedDate && selectedLine">
      <!-- 24小时客流量趋势折线图 -->
      <el-col :span="12">
        <div class="chart-container">
          <h3>24小时客流量趋势</h3>
          <div ref="hourlyTrendChart" class="chart"></div>
        </div>
      </el-col>
      <!-- 站点客流量排名柱状图 -->
      <el-col :span="12">
        <div class="chart-container">
          <h3>站点客流量排名</h3>
          <div ref="stationRankingChart" class="chart"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;" v-if="selectedDate && selectedLine">
      <!-- 客流成分构成饼图 -->
      <el-col :span="12">
        <div class="chart-container">
          <h3>客流成分构成</h3>
          <div ref="passengerCompositionChart" class="chart"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import api from '@/api'

export default {
  name: 'Dashboard',
  setup() {
    const selectedDate = ref('2015-01-01')
    const selectedLine = ref('')
    const lines = ref([])
    const summaryData = ref({
      totalPassengers: 0,
      busiestLine: '无',
      hottestStation: '无',
      avgPassengers: 0
    })
    
    // 图表引用
    const hourlyTrendChart = ref(null)
    const stationRankingChart = ref(null)
    const passengerCompositionChart = ref(null)
    
    // 地图引用
    const mapContainer = ref(null)
    let amapInstance = null
    let heatmapLayer = null
    let polylineLayer = null
    let allPolylineLayers = [] // 存储所有线路路径图层
    
    // 初始化高德地图
    const initMap = async () => {
      if (!mapContainer.value) return
      
      // 等待DOM更新
      await nextTick()
      
      // 动态加载高德地图API
      if (!window.AMap) {
        console.log('开始加载高德地图API')
        await loadAMapScript()
        console.log('高德地图API加载完成，检查API可用性')
      }
      
      // 确保地图API已加载
      if (!window.AMap) {
        console.error('高德地图API未加载')
        ElMessage.error('地图API加载失败')
        return
      }
      
      console.log('AMap对象存在，检查插件:', !!window.AMap.Heatmap)
      
      // 创建地图实例
      amapInstance = new AMap.Map(mapContainer.value, {
        zoom: 8,
        center: [106.550455, 29.563761], // 重庆坐标，作为成渝地区中心点
        mapStyle: 'amap://styles/normal'
      })
      
      // 等待地图加载完成
      return new Promise((resolve) => {
        setTimeout(() => {
          console.log('地图实例创建完成')
          resolve()
        }, 1500) // 增加等待时间
      })
    }
    
    // 加载高德地图脚本
    const loadAMapScript = () => {
      return new Promise((resolve, reject) => {
        if (window.AMap && window.AMap.Heatmap) {
          console.log('热力图插件已存在')
          resolve()
          return
        }
        
        // 移除任何现有的高德地图脚本以避免冲突
        const existingScripts = document.querySelectorAll('script[src*="webapi.amap.com"]')
        existingScripts.forEach(script => {
          script.remove()
        })
        
        // 清除全局AMap对象（如果存在）
        if (window.AMap) {
          delete window.AMap
        }
        
        const script = document.createElement('script')
        script.type = 'text/javascript'
        script.src = 'https://webapi.amap.com/maps?v=1.4.15&key=7f7e461d1a28e5fea6c84e2f1e7a4d1a&plugin=AMap.Heatmap'
        script.onload = () => {
          console.log('高德地图主脚本加载完成')
          // 延迟确保API完全初始化
          setTimeout(() => {
            if (window.AMap && window.AMap.plugin) {
              console.log('开始加载热力图插件')
              // 使用高德地图的插件加载机制
              window.AMap.plugin(['AMap.Heatmap'], () => {
                console.log('热力图插件加载完成')
                resolve()
              })
            } else {
              console.error('高德地图API未正确初始化')
              reject(new Error('高德地图API未正确初始化'))
            }
          }, 2000) // 增加延迟时间以确保API完全初始化
        }
        script.onerror = () => {
          console.error('高德地图脚本加载失败')
          reject(new Error('高德地图脚本加载失败'))
        }
        document.head.appendChild(script)
      })
    }
    
    // 创建热力图图例
    const createHeatmapLegend = (minValue, maxValue) => {
      // 移除之前的图例（如果存在）
      const existingLegend = document.getElementById('heatmap-legend')
      if (existingLegend) {
        existingLegend.remove()
      }
      
      // 创建图例容器
      const legend = document.createElement('div')
      legend.id = 'heatmap-legend'
      legend.style.position = 'absolute'
      legend.style.top = '10px'
      legend.style.left = '10px'
      legend.style.background = 'white'
      legend.style.padding = '10px'
      legend.style.borderRadius = '4px'
      legend.style.boxShadow = '0 2px 10px rgba(0,0,0,0.3)'
      legend.style.zIndex = '1000'
      legend.style.fontFamily = 'Arial, sans-serif'
      legend.style.fontSize = '12px'
      legend.style.lineHeight = '1.4'
      legend.style.color = '#333'
      
      // 创建图例标题
      const title = document.createElement('div')
      title.textContent = '客流密度图例'
      title.style.fontWeight = 'bold'
      title.style.marginBottom = '8px'
      title.style.textAlign = 'center'
      legend.appendChild(title)
      
      // 创建颜色条
      const colorBarContainer = document.createElement('div')
      colorBarContainer.style.display = 'flex'
      colorBarContainer.style.alignItems = 'center'
      colorBarContainer.style.marginBottom = '5px'
      
      const colorBar = document.createElement('div')
      colorBar.style.width = '120px'
      colorBar.style.height = '16px'
      // 创建渐变背景：从蓝色(低客流)到红色(高客流)
      colorBar.style.background = 'linear-gradient(to right, blue, cyan, green, yellow, orange, red)'
      colorBarContainer.appendChild(colorBar)
      
      legend.appendChild(colorBarContainer)
      
      // 创建最小值和最大值标签
      const labelsContainer = document.createElement('div')
      labelsContainer.style.display = 'flex'
      labelsContainer.style.justifyContent = 'space-between'
      labelsContainer.style.marginTop = '2px'
      
      const minLabel = document.createElement('span')
      minLabel.textContent = minValue
      
      const maxLabel = document.createElement('span')
      maxLabel.textContent = maxValue
      
      labelsContainer.appendChild(minLabel)
      labelsContainer.appendChild(maxLabel)
      legend.appendChild(labelsContainer)
      
      // 将图例添加到地图容器
      if (mapContainer.value) {
        mapContainer.value.appendChild(legend)
      }
    }
    
    // 加载站点客流数据（在地图上标注有客流的站点）
    const loadHeatmap = async (date, lineId) => {
      console.log('开始加载站点客流数据')
      
      if (!amapInstance) {
        console.log('地图实例不存在，初始化地图')
        await initMap()
      }
      
      if (!amapInstance) {
        console.error('地图实例初始化失败')
        ElMessage.error('地图初始化失败')
        return
      }
      
      try {
        // 根据线路ID获取站点数据
        const lineIdNum = lineId === 'all' ? null : parseInt(lineId)
        
        // 先移除之前的标记和图层
        if (amapInstance) {
          amapInstance.clearMap()
        }
        
        console.log('开始绘制线路路径')
        
        // 绘制线路路径（即使是全部线路也需要绘制）
        await drawLinePath(lineIdNum, date)
        
        // 获取站点客流数据（无论是特定线路还是全部线路）
        try {
          let lineStations = [];
          
          if (lineIdNum) {
            // 获取特定线路的站点客流数据
            const response = await api.get('/line-stations/with-passenger-data', {
              params: {
                lineId: lineIdNum,
                date: formatDateForBackend(date)
              }
            });
            
            console.log('获取线路站点客流数据成功:', response);
            
            // 检查响应格式，确保是数组
            lineStations = Array.isArray(response) ? response : response.content || [];
          } else {
            // 在全部线路模式下，获取所有线路的站点客流数据
            const allLinesResponse = await api.get('/data/lines', {
              params: {
                date: formatDateForBackend(date)
              }
            });
            
            const allLines = Array.isArray(allLinesResponse) ? allLinesResponse : [];
            console.log('获取到的所有线路:', allLines);
            
            // 获取所有线路的站点数据
            for (const line of allLines) {
              try {
                const response = await api.get('/line-stations/with-passenger-data', {
                  params: {
                    lineId: line.id,
                    date: formatDateForBackend(date)
                  }
                });
                
                const lineData = Array.isArray(response) ? response : response.content || [];
                lineStations = lineStations.concat(lineData);
              } catch (error) {
                console.error(`获取线路 ${line.id} 的站点数据失败:`, error);
              }
            }
            
            console.log('合并后的所有线路站点数据:', lineStations);
          }
          
          // 获取有客流数据的站点ID
          const stationIds = lineStations.map(item => item.stationId).filter((id, index, self) => self.indexOf(id) === index); // 去重
          if (stationIds.length > 0) {
            // 获取站点详细信息
            const stationResponse = await api.get('/stations/by-ids', {
              params: {
                ids: stationIds.join(',')
              }
            });
            
            console.log('获取站点详细信息成功:', stationResponse);
            
            // 结合客流数据和站点信息，只保留有经纬度和有客流数据的站点
            const stationsWithPassengerData = stationResponse.map(station => {
              // 获取该站点在所有线路中的客流数据总和
              const matchingLineStations = lineStations.filter(ls => ls.stationId === station.stationId);
              const totalPassengerCount = matchingLineStations.reduce((sum, ls) => sum + (ls.passengerCount || 0), 0);
              return {
                ...station,
                lng: station.longitude,
                lat: station.latitude,
                passengerCount: totalPassengerCount
              };
            }).filter(station => {
              // 只保留有经纬度和有客流数据的站点
              const hasCoordinates = station.longitude && station.latitude;
              const hasPassengerData = station.passengerCount > 0;
              if (!hasCoordinates) {
                console.log('站点缺少坐标信息:', station.stationName || station.name, 'ID:', station.stationId);
              }
              if (!hasPassengerData) {
                console.log('站点无客流数据:', station.stationName || station.name, 'ID:', station.stationId, '客流:', station.passengerCount);
              }
              return hasCoordinates && hasPassengerData;
            });
            
            console.log('最终筛选后的站点:', stationsWithPassengerData.map(s => ({
              name: s.stationName,
              id: s.stationId,
              count: s.passengerCount,
              lng: s.lng,
              lat: s.lat
            })));
            
            console.log('最终有效的站点:', stationsWithPassengerData);
            
            // 延迟一点时间再添加站点标记，避免渲染冲突
            await new Promise(resolve => setTimeout(resolve, 500));
            
            console.log('开始添加站点标记，数量:', stationsWithPassengerData.length);
            
            // 在地图上标注有客流数据的站点
            if (amapInstance) {
              // 延迟添加标记，确保地图实例完全就绪
              await new Promise(resolve => setTimeout(resolve, 500));
              
              // 计算所有站点中的最大和最小客流值，用于颜色渐变
              if (stationsWithPassengerData.length > 0) {
                const passengerCounts = stationsWithPassengerData.map(s => s.passengerCount);
                const minPassengerCount = Math.min(...passengerCounts);
                const maxPassengerCount = Math.max(...passengerCounts);
                
                stationsWithPassengerData.forEach(station => {
                  console.log('添加站点标记:', station.stationName, station.lng, station.lat, '客流:', station.passengerCount);
                  const stationName = station.stationName || station.name || station.station_name || station.title || '未知站点';
                  
                  // 确保经纬度有效
                  const lng = parseFloat(station.lng);
                  const lat = parseFloat(station.lat);
                  
                  if (!isNaN(lng) && !isNaN(lat)) {
                    // 根据客流数量计算颜色（客流越大，颜色越红/暖色）
                    let color = '#00f' // 默认蓝色
                    if (maxPassengerCount !== minPassengerCount) {
                      // 计算归一化值 (0-1)
                      const normalizedValue = (station.passengerCount - minPassengerCount) / (maxPassengerCount - minPassengerCount);
                      
                      // 使用颜色渐变：从蓝色(低客流)到红色(高客流)
                      const r = Math.floor(255 * normalizedValue);
                      const g = Math.floor(255 * (1 - normalizedValue));
                      const b = Math.floor(255 * (1 - normalizedValue));
                      color = `rgb(${r}, ${g}, ${b})`;
                    } else {
                      // 如果所有站点客流相同，使用中间颜色
                      color = 'rgb(128, 128, 255)';
                    }
                    
                    // 创建自定义图标，使用根据客流计算的颜色
                    const marker = new AMap.Marker({
                      position: new AMap.LngLat(lng, lat),
                      title: stationName,
                      label: {
                        content: `${stationName}<br/>客流: ${station.passengerCount}`,
                        offset: new AMap.Pixel(10, 20)
                      },
                      // 设置标记图标，使用自定义颜色
                      icon: new AMap.Icon({
                        // 使用base64编码的圆形图标，颜色根据客流动态变化
                        image: `data:image/svg+xml;base64,${btoa(`<svg xmlns="http://www.w3.org/2000/svg" width="30" height="30" viewBox="0 0 30 30"><circle cx="15" cy="15" r="8" fill="${color}" stroke="#fff" stroke-width="2"/></svg>`)}`,
                        size: new AMap.Size(30, 30),
                        imageSize: new AMap.Size(30, 30)
                      })
                    });
                    
                    // 添加点击事件
                    marker.on('click', () => {
                      const infoWindow = new AMap.InfoWindow({
                        content: `<div class="info-window">
                                <h3>${stationName}</h3>
                                <p>客流数量: ${station.passengerCount}</p>
                                <p>经度: ${station.lng}</p>
                                <p>纬度: ${station.lat}</p>
                              </div>`,
                        offset: new AMap.Pixel(0, -20)
                      });
                      infoWindow.open(amapInstance, marker.getPosition());
                    });
                    
                    amapInstance.add(marker);
                  } else {
                    console.warn('无效的经纬度，跳过站点:', station);
                  }
                });
                
                // 创建热力图图例
                createHeatmapLegend(minPassengerCount, maxPassengerCount);
              }
              
              // 确保地图视野包含所有标记
              if (stationsWithPassengerData.length > 0) {
                amapInstance.setFitView();
              }
            } else {
              console.error('地图实例不存在，无法添加标记');
            }
          }
        } catch (error) {
          console.error('获取站点客流数据失败:', error);
          ElMessage.error('获取站点客流数据失败');
        }
      } catch (error) {
        console.error('加载站点客流数据失败:', error)
        ElMessage.error('加载站点客流数据失败')
      }
    }
          
    // 绘制线路路径
    const drawLinePath = async (lineId, date) => {
      try {
        console.log('开始绘制线路路径，lineId:', lineId, 'date:', date)
                    
        // 移除之前的所有线路路径
        allPolylineLayers.forEach(layer => {
          if (amapInstance) {
            amapInstance.remove(layer)
          }
        })
        allPolylineLayers = [] // 清空数组
                    
        // 确保高德地图API可用
        if (!window.AMap) {
          console.error('高德地图API未加载')
          return
        }
            
        // 如果选择全部线路，则绘制所有线路
        if (!lineId) {
          // 获取所有线路
          const allLinesResponse = await api.get('/data/lines', {
            params: {
              date: formatDateForBackend(date)
            }
          })
              
          const allLines = Array.isArray(allLinesResponse) ? allLinesResponse : []
          console.log('获取到的所有线路:', allLines)
              
          // 为每条线路绘制路径
          for (const line of allLines) {
            await drawSingleLinePath(line.id, date)
          }
              
          return
        } else {
          // 绘制单条线路
          await drawSingleLinePath(lineId, date)
        }
            
      } catch (error) {
        console.error('绘制线路路径失败:', error)
        // 这里可以选择性地显示错误消息，因为线路路径不是主要功能
      }
    }
        
    // 绘制单条线路路径的辅助函数
    const drawSingleLinePath = async (lineId, date) => {
      try {
        console.log('绘制单条线路路径，lineId:', lineId, 'date:', date)
                    
        // 获取线路站点的客流数据
        const passengerDataResponse = await api.get('/line-stations/with-passenger-data', {
          params: {
            lineId: lineId,
            date: formatDateForBackend(date)
          }
        })
                    
        console.log('线路站点客流数据:', passengerDataResponse)
                    
        // 检查响应格式，确保是数组
        const passengerLineStations = Array.isArray(passengerDataResponse) ? passengerDataResponse : passengerDataResponse.content || []
                    
        if (!passengerLineStations || passengerLineStations.length === 0) {
          console.log('没有获取到线路站点客流数据，无法绘制路径')
          return
        }
                    
        // 获取有客流数据的站点ID
        const stationIds = passengerLineStations.map(item => item.stationId)
        if (stationIds.length === 0) {
          console.log('没有有客流数据的站点，无法绘制路径')
          return
        }
                    
        // 获取站点详细信息
        const stationResponse = await api.get('/stations/by-ids', {
          params: {
            ids: stationIds.join(',')
          }
        })
                    
        console.log('有客流数据的站点详细信息:', stationResponse)
                    
        // 获取所有有客流数据的站点坐标（passengerCount > 0）
        const stationsWithCoords = []
        // 保持原始的线路站点顺序，包含距离信息
        passengerLineStations.forEach((lineStation, index) => {
          // 只处理有客流数据的站点
          if (lineStation.passengerCount > 0) {
            const station = stationResponse.find(s => s.stationId === lineStation.stationId)
            if (station && station.longitude && station.latitude) {
              const lng = parseFloat(station.longitude)
              const lat = parseFloat(station.latitude)
              if (!isNaN(lng) && !isNaN(lat)) {
                // 保留线路站点的原始信息，包括在线路上的顺序
                stationsWithCoords.push({
                  ...station,
                  lng: lng,
                  lat: lat,
                  passengerCount: lineStation.passengerCount,
                  // 从原始的lineStation对象中获取顺序信息
                  lineStationId: lineStation.lineStationId,
                  distance: lineStation.distance,
                  stopFlag: lineStation.stopFlag
                })
                console.log(`路径点 ${stationsWithCoords.length}: ${station.stationName || station.name}, 坐标: [${lng}, ${lat}], 客流: ${lineStation.passengerCount}, 距离: ${lineStation.distance}`)
              } else {
                console.warn(`站点 ${station.stationName || station.name} 坐标无效: lng=${station.longitude}, lat=${station.latitude}`)
              }
            } else {
              console.warn(`站点ID ${lineStation.stationId} 未找到详细信息或缺少坐标`)
            }
          }
        })
                    
        console.log('有客流数据的站点:', stationsWithCoords.map(s => ({
          name: s.stationName,
          lng: s.lng,
          lat: s.lat,
          count: s.passengerCount,
          distance: s.distance
        })))
                    
        // 按照线路站点的lineStationId进行排序，形成正确的路径
        if (stationsWithCoords.length >= 2) {
          // 按照lineStationId排序（代表在线路上的顺序）
          const sortedStations = [...stationsWithCoords].sort((a, b) => {
            // 使用lineStationId排序
            if (a.lineStationId !== undefined && b.lineStationId !== undefined) {
              return a.lineStationId - b.lineStationId
            } else {
              // 如果没有lineStationId，按原始顺序
              return 0
            }
          })
                      
          console.log('按lineStationId排序的站点顺序:', sortedStations.map(s => ({
            name: s.stationName,
            lng: s.lng,
            lat: s.lat,
            lineStationId: s.lineStationId
          })))
                      
          // 创建路径坐标数组
          var path = sortedStations.map(station => [station.lng, station.lat])
        } else {
          // 如果站点数量少于2个，直接使用原始顺序
          var path = stationsWithCoords.map(station => [station.lng, station.lat])
        }
            
        console.log('线路路径点数量:', path.length, '路径坐标:', path)
                    
        if (path.length >= 2) { // 至少需要两个点才能绘制线
          // 创建折线，为不同线路使用不同颜色
          const colors = ['#3366FF', '#FF6B6B', '#4ECDC4', '#45B7D1', '#96CEB4', '#FFEAA7', '#DDA0DD', '#98D8C8', '#F7DC6F', '#BB8FCE']
          // 将lineId转换为安全的索引值，使用更均匀的分布算法
          let hashValue;
          if (typeof lineId === 'number') {
            // 使用一个更复杂的哈希函数来减少冲突
            hashValue = Math.abs(lineId * 2654435761) % 2147483648; // 使用黄金比例相关的质数
          } else {
            // 处理字符串类型的lineId，将其转换为数字哈希
            let hash = 0;
            const str = lineId.toString();
            for (let i = 0; i < str.length; i++) {
              const char = str.charCodeAt(i);
              hash = ((hash << 5) - hash) + char;
              hash = hash & hash; // 转换为32位整数
            }
            hashValue = Math.abs(hash);
          }
          const colorIndex = hashValue % colors.length;
          const color = colors[colorIndex];
          console.log('线路ID:', lineId, '哈希值:', hashValue, '颜色索引:', colorIndex, '颜色:', color)
              
          const singlePolyline = new AMap.Polyline({
            path: path,
            strokeColor: color, // 使用不同颜色区分线路
            strokeWeight: 6, // 线条宽度，增加到6px使线条更粗
            strokeOpacity: 1.0, // 线条透明度，设置为1.0使线条颜色更深
            strokeStyle: 'solid', // 线条样式
            showDir: false // 不显示方向箭头
          })
                    
          amapInstance.add(singlePolyline)
          allPolylineLayers.push(singlePolyline) // 添加到数组中，以便后续管理
                    
          console.log('线路路径绘制成功，线路ID:', lineId)
        } else {
          console.log('路径点数量不足，无法绘制线路路径')
        }
      } catch (error) {
        console.error('绘制单条线路路径失败:', error)
        // 这里可以选择性地显示错误消息，因为线路路径不是主要功能
      }
    }
          
    // 日期变更处理
    const onDateChange = async (value) => {
      console.log('日期变更:', value)
      if (value) {
        await loadLines(value)
      } else {
        lines.value = []
        selectedLine.value = ''
      }
    }
    
    // 线路变更处理
    const onLineChange = async (value) => {
      console.log('线路变更:', value)
      if (selectedDate.value && value) {
        await loadData(selectedDate.value, value)
      }
    }
    
    // 将日期格式从 YYYY-MM-DD 转换为 YYYYMMDD
    const formatDateForBackend = (dateString) => {
      if (!dateString) return ''
      return dateString.replace(/-/g, '')
    }
    
    // 加载线路数据 - 使用真实API
    const loadLines = async (date) => {
      try {
        // 调用后端API获取指定日期的线路数据
        // 将日期格式转换为后端期望的 YYYYMMDD 格式
        const formattedDate = formatDateForBackend(date)
        const response = await api.get('/data/lines', {
          params: {
            date: formattedDate
          }
        })
        
        lines.value = response || []
        selectedLine.value = ''
        resetData()
      } catch (error) {
        console.error('加载线路数据失败:', error)
        ElMessage.error('加载线路数据失败')
      }
    }
    
    // 加载数据
    const loadData = async (date, lineId) => {
      try {
        // 根据日期和线路ID获取指标数据
        // 使用原始日期格式（YYYY-MM-DD）传递给API，后端会进行格式转换
        const lineIdNum = lineId === 'all' ? null : parseInt(lineId)
        
        const response = await api.get('/dashboard/summary', {
          params: {
            date: date,
            lineId: lineIdNum
          }
        })
        
        // 更新指标卡数据
        summaryData.value = {
          totalPassengers: response.totalPassengers,
          busiestLine: response.busiestLine,
          hottestStation: response.hottestStation,
          avgPassengers: response.avgPassengers || 0
        }
        
        // 加载图表数据
        await loadHourlyTrendChart(date, lineId)
        await loadStationRankingChart(date, lineId)
        await loadPassengerCompositionChart(date, lineId)
        
        // 加载热力图
        await loadHeatmap(date, lineId)
      } catch (error) {
        console.error('加载数据失败:', error)
        ElMessage.error('加载数据失败')
      }
    }
    
    // 重置数据
    const resetData = () => {
      summaryData.value = {
        totalPassengers: 0,
        busiestLine: '无',
        hottestStation: '无',
        avgPassengers: 0
      }
      
      // 清空图表
      if (hourlyTrendChart.value) {
        const chart = echarts.getInstanceByDom(hourlyTrendChart.value)
        if (chart) chart.clear()
      }
      if (stationRankingChart.value) {
        const chart = echarts.getInstanceByDom(stationRankingChart.value)
        if (chart) chart.clear()
      }
      if (passengerCompositionChart.value) {
        const chart = echarts.getInstanceByDom(passengerCompositionChart.value)
        if (chart) chart.clear()
      }
    }
    
    // 加载24小时客流量趋势折线图
    const loadHourlyTrendChart = async (date, lineId) => {
      await nextTick()
      if (!hourlyTrendChart.value) return
      
      const chart = echarts.init(hourlyTrendChart.value)
      
      try {
        // 调用后端API获取真实数据
        const lineIdNum = lineId === 'all' ? null : parseInt(lineId)
        
        const response = await api.get('/dashboard/hourly-trend', {
          params: {
            date: date,
            lineId: lineIdNum
          }
        })
        
        if (response.success) {
          const hours = response.hours
          const passengerCounts = response.passengerCounts
          
          const option = {
            title: {
              text: '24小时客流量趋势',
              left: 'center'
            },
            tooltip: {
              trigger: 'axis'
            },
            xAxis: {
              type: 'category',
              data: hours
            },
            yAxis: {
              type: 'value',
              name: '客流量(人次)'
            },
            series: [{
              data: passengerCounts,
              type: 'line',
              smooth: true,
              name: '客流量',
              itemStyle: {
                color: '#5470c6'
              }
            }]
          }
          
          chart.setOption(option)
        } else {
          console.error('获取小时趋势数据失败:', response.message)
          ElMessage.error('获取小时趋势数据失败')
        }
      } catch (error) {
        console.error('加载小时趋势数据失败:', error)
        ElMessage.error('加载小时趋势数据失败')
      }
      
      window.addEventListener('resize', () => chart.resize())
    }
    
    // 加载站点客流量排名柱状图
    const loadStationRankingChart = async (date, lineId) => {
      await nextTick()
      if (!stationRankingChart.value) return
      
      const chart = echarts.init(stationRankingChart.value)
      
      try {
        // 调用后端API获取真实数据
        const lineIdNum = lineId === 'all' ? null : parseInt(lineId)
        
        const response = await api.get('/dashboard/station-ranking', {
          params: {
            date: date,
            lineId: lineIdNum
          }
        })
        
        if (response.success) {
          const stations = response.stations
          const passengerCounts = response.passengerCounts
          
          const option = {
            title: {
              text: '站点客流量排名',
              left: 'center'
            },
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow'
              }
            },
            xAxis: {
              type: 'value',
              name: '客流量(人次)'
            },
            yAxis: {
              type: 'category',
              data: stations,
              axisLabel: {
                interval: 0,
                rotate: 0
              }
            },
            series: [{
              data: passengerCounts,
              type: 'bar',
              name: '客流量',
              itemStyle: {
                color: '#91cc75'
              }
            }]
          }
          
          chart.setOption(option)
        } else {
          console.error('获取站点排名数据失败:', response.message)
          ElMessage.error('获取站点排名数据失败')
        }
      } catch (error) {
        console.error('加载站点排名数据失败:', error)
        ElMessage.error('加载站点排名数据失败')
      }
      
      window.addEventListener('resize', () => chart.resize())
    }
    
    // 加载客流成分构成饼图
    const loadPassengerCompositionChart = async (date, lineId) => {
      await nextTick()
      if (!passengerCompositionChart.value) return
      
      const chart = echarts.init(passengerCompositionChart.value)
      
      try {
        // 调用后端API获取真实数据
        const lineIdNum = lineId === 'all' ? null : parseInt(lineId)
        
        const response = await api.get('/dashboard/passenger-composition', {
          params: {
            date: date,
            lineId: lineIdNum
          }
        })
        
        if (response.success) {
          const seatTypes = response.seatTypes
          
          const option = {
            title: {
              text: '客流成分构成',
              left: 'center'
            },
            tooltip: {
              trigger: 'item',
              formatter: '{a} <br/>{b}: {c} ({d}%)'
            },
            legend: {
              orient: 'horizontal',
              bottom: 'bottom'
            },
            series: [{
              name: '座位类型',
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
                formatter: '{b}: {d}%'
              },
              emphasis: {
                label: {
                  show: true,
                  fontSize: '16',
                  fontWeight: 'bold'
                }
              },
              data: seatTypes
            }]
          }
          
          chart.setOption(option)
        } else {
          console.error('获取客流成分数据失败:', response.message)
          ElMessage.error('获取客流成分数据失败')
        }
      } catch (error) {
        console.error('加载客流成分数据失败:', error)
        ElMessage.error('加载客流成分数据失败')
      }
      
      window.addEventListener('resize', () => chart.resize())
    }
    
    onMounted(async () => {
      // 初始化时加载线路数据
      if (selectedDate.value) {
        await loadLines(selectedDate.value)
      }
      
      // 初始化地图
      await initMap()
    })
    
    return {
      selectedDate,
      selectedLine,
      lines,
      summaryData,
      hourlyTrendChart,
      stationRankingChart,
      passengerCompositionChart,
      mapContainer,
      onDateChange,
      onLineChange
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.kpi-card {
  background: #f0f2f5;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.kpi-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}

.kpi-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.kpi-desc {
  font-size: 12px;
  color: #909399;
}

.chart-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  height: 400px;
}

.chart-container h3 {
  margin: 0 0 15px 0;
  text-align: center;
}

.chart {
  width: 100%;
  height: 320px;
}

.map-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  height: 500px;
}

.map-container h3 {
  margin: 0 0 15px 0;
  text-align: center;
}

.map {
  width: 100%;
  height: 420px;
}
</style>