<template>
  <div class="data-import-container">
    <h2>数据导入</h2>
    <p class="description">上传Excel或CSV文件导入铁路客运数据</p>
    
    <el-card class="import-card">
      <el-tabs v-model="activeTab" type="card">
        <!-- 站点数据导入 -->
        <el-tab-pane label="站点数据导入" name="stations">
          <div class="import-section">
            <h3>导入站点数据</h3>
            <p>支持Excel格式(.xlsx)或CSV格式(.csv)，列顺序：站点id,站点名称,站点code,站点电报码,简称</p>
            <el-upload
              class="upload-demo"
              drag
              :http-request="uploadStations"
              :on-success="handleImportSuccess"
              :on-error="handleImportError"
              :show-file-list="false"
              accept=".xlsx,.csv"
              name="file"
              :auto-upload="true"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">
                拖拽文件到此处或<em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  支持.xlsx和.csv格式的文件
                </div>
              </template>
            </el-upload>
          </div>
        </el-tab-pane>

        <!-- 列车数据导入 -->
        <el-tab-pane label="列车数据导入" name="trains">
          <div class="import-section">
            <h3>导入列车数据</h3>
            <p>支持Excel格式(.xlsx)或CSV格式(.csv)，列顺序：列车编码,列车代码,列车运量</p>
            <el-upload
              class="upload-demo"
              drag
              :http-request="uploadTrains"
              :on-success="handleImportSuccess"
              :on-error="handleImportError"
              :show-file-list="false"
              accept=".xlsx,.csv"
              name="file"
              :auto-upload="true"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">
                拖拽文件到此处或<em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  支持.xlsx和.csv格式的文件
                </div>
              </template>
            </el-upload>
          </div>
        </el-tab-pane>

        <!-- 线路站点数据导入 -->
        <el-tab-pane label="线路站点导入" name="lineStations">
          <div class="import-section">
            <h3>导入线路站点数据</h3>
            <p>支持Excel格式(.xlsx)或CSV格式(.csv)，列顺序：运营线路编码,站点id,线路站点id,运营线路站间距离,是否要停靠</p>
            <el-upload
              class="upload-demo"
              drag
              :http-request="uploadLineStations"
              :on-success="handleImportSuccess"
              :on-error="handleImportError"
              :show-file-list="false"
              accept=".xlsx,.csv"
              name="file"
              :auto-upload="true"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">
                拖拽文件到此处或<em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  支持.xlsx和.csv格式的文件
                </div>
              </template>
            </el-upload>
          </div>
        </el-tab-pane>

        <!-- 票务销售数据导入 -->
        <el-tab-pane label="票务销售导入" name="ticketSales">
          <div class="import-section">
            <h3>导入票务销售数据</h3>
            <p>支持Excel格式(.xlsx)或CSV格式(.csv)，列顺序：序号,运营线路编码,列车编码,站点id,运行日期,到达时间,出发时间,上客量,下客量,车票类型,车票价格,座位类型编码,起点站电报码,终到站电报码,列车等级码,列车类型码,售票站,最远到达站,售票时间,到达站,收入</p>
            <el-upload
              class="upload-demo"
              drag
              :http-request="uploadTicketSales"
              :on-success="handleImportSuccess"
              :on-error="handleImportError"
              :show-file-list="false"
              accept=".xlsx,.csv"
              name="file"
              :auto-upload="true"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">
                拖拽文件到此处或<em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  支持.xlsx和.csv格式的文件
                </div>
              </template>
            </el-upload>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 数据查询部分 -->
    <el-card class="query-card" style="margin-top: 20px;">
      <h3>数据查询</h3>
      <el-tabs v-model="queryActiveTab" type="card">
        <!-- 站点查询 -->
        <el-tab-pane label="站点查询" name="queryStations">
          <div class="query-section">
            <el-input 
              v-model="stationQuery" 
              placeholder="输入站点名称进行搜索" 
              style="max-width: 300px; margin-right: 10px;"
              clearable
            ></el-input>
            <el-button type="primary" @click="searchStations">搜索</el-button>
            <el-button @click="getAllStations">查看全部</el-button>
            
            <el-table :data="queriedStations" style="margin-top: 20px; width: 100%;" :loading="loading.stations">
              <el-table-column prop="stationId" label="站点ID" width="100"></el-table-column>
              <el-table-column prop="stationName" label="站点名称" width="200"></el-table-column>
              <el-table-column prop="stationCode" label="站点Code" width="120"></el-table-column>
              <el-table-column prop="stationTelecode" label="站点电报码" width="120"></el-table-column>
              <el-table-column prop="abbreviation" label="简称" width="120"></el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <el-pagination
              v-model:current-page="stationPagination.currentPage"
              v-model:page-size="stationPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="stationPagination.total"
              @size-change="handleStationSizeChange"
              @current-change="handleStationCurrentChange"
              style="margin-top: 20px;"
            />
          </div>
        </el-tab-pane>
        
        <!-- 列车查询 -->
        <el-tab-pane label="列车查询" name="queryTrains">
          <div class="query-section">
            <el-button type="primary" @click="getAllTrains">查看全部列车</el-button>
            
            <el-table :data="queriedTrains" style="margin-top: 20px; width: 100%;" :loading="loading.trains">
              <el-table-column prop="trainId" label="列车ID" width="100"></el-table-column>
              <el-table-column prop="trainCode" label="列车代码" width="150"></el-table-column>
              <el-table-column prop="capacity" label="列车运量" width="100"></el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <el-pagination
              v-model:current-page="trainPagination.currentPage"
              v-model:page-size="trainPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="trainPagination.total"
              @size-change="handleTrainSizeChange"
              @current-change="handleTrainCurrentChange"
              style="margin-top: 20px;"
            />
          </div>
        </el-tab-pane>
        
        <!-- 线路站点查询 -->
        <el-tab-pane label="线路站点查询" name="queryLineStations">
          <div class="query-section">
            <el-input 
              v-model="lineIdQuery" 
              placeholder="输入线路ID查询站点" 
              style="max-width: 200px; margin-right: 10px;"
              type="number"
            ></el-input>
            <el-button type="primary" @click="getLineStationsByLineId">按线路查询</el-button>
            <el-button @click="getAllLineStations">查看全部</el-button>
            
            <el-table :data="queriedLineStations" style="margin-top: 20px; width: 100%;" :loading="loading.lineStations">
              <el-table-column prop="id" label="ID" width="80"></el-table-column>
              <el-table-column prop="lineId" label="线路ID" width="100"></el-table-column>
              <el-table-column prop="stationId" label="站点ID" width="100"></el-table-column>
              <el-table-column prop="distance" label="站间距离" width="120"></el-table-column>
              <el-table-column prop="stopFlag" label="是否停靠" width="100"></el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <el-pagination
              v-model:current-page="lineStationPagination.currentPage"
              v-model:page-size="lineStationPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="lineStationPagination.total"
              @size-change="handleLineStationSizeChange"
              @current-change="handleLineStationCurrentChange"
              style="margin-top: 20px;"
            />
          </div>
        </el-tab-pane>
        
        <!-- 票务销售查询 -->
        <el-tab-pane label="票务销售查询" name="queryTicketSales">
          <div class="query-section">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="margin-right: 10px;"
            ></el-date-picker>
            <el-button type="primary" @click="getTicketSalesByDateRange">按日期查询</el-button>
            <el-button @click="getAllTicketSales">查看全部</el-button>
            
            <el-table :data="queriedTicketSales" style="margin-top: 20px; width: 100%;" :loading="loading.ticketSales">
              <el-table-column prop="id" label="ID" width="80"></el-table-column>
              <el-table-column prop="lineId" label="线路ID" width="100"></el-table-column>
              <el-table-column prop="trainId" label="列车ID" width="100"></el-table-column>
              <el-table-column prop="stationId" label="站点ID" width="100"></el-table-column>
              <el-table-column prop="operationDate" label="运行日期" width="120"></el-table-column>
              <el-table-column prop="boardingCount" label="上客量" width="100"></el-table-column>
              <el-table-column prop="alightingCount" label="下客量" width="100"></el-table-column>
              <el-table-column prop="revenue" label="收入" width="100"></el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <el-pagination
              v-model:current-page="ticketSalePagination.currentPage"
              v-model:page-size="ticketSalePagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="ticketSalePagination.total"
              @size-change="handleTicketSaleSizeChange"
              @current-change="handleTicketSaleCurrentChange"
              style="margin-top: 20px;"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import api from '../api/index.js'

const activeTab = ref('stations')
const queryActiveTab = ref('queryStations')

// 查询相关响应式数据
const stationQuery = ref('')
const lineIdQuery = ref('')
const dateRange = ref([])

// 查询结果数据
const queriedStations = ref([])
const queriedTrains = ref([])
const queriedLineStations = ref([])
const queriedTicketSales = ref([])

// 分页数据
const stationPagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const trainPagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const lineStationPagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const ticketSalePagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 加载状态
const loading = ref({
  stations: false,
  trains: false,
  lineStations: false,
  ticketSales: false
})

// 在组件挂载后获取站点数据
onMounted(() => {
  getAllStations()
})

// 自定义上传方法
const uploadStations = async (options) => {
  const file = options.file
  
  // 验证文件类型
  const fileName = file.name.toLowerCase()
  if (!fileName.endsWith('.csv') && !fileName.endsWith('.xlsx') && !fileName.endsWith('.xls')) {
    ElMessage.error('仅支持CSV、XLSX或XLS格式的文件')
    options.onError(new Error('不支持的文件格式'))
    return
  }
  
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    // 不设置Content-Type，让浏览器自动设置正确的boundary
    const response = await api.post('/data/stations/import', formData)
    console.log('站点上传响应:', response)
    // response已经是后端返回的JSON对象，不需要再访问response.data
    options.onSuccess(response || { success: true, message: '导入成功' })
  } catch (error) {
    console.error('站点数据导入错误:', error)
    options.onError(error)
  }
}

const uploadTrains = async (options) => {
  const file = options.file
  
  // 验证文件类型
  const fileName = file.name.toLowerCase()
  if (!fileName.endsWith('.csv') && !fileName.endsWith('.xlsx') && !fileName.endsWith('.xls')) {
    ElMessage.error('仅支持CSV、XLSX或XLS格式的文件')
    options.onError(new Error('不支持的文件格式'))
    return
  }
  
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    // 不设置Content-Type，让浏览器自动设置正确的boundary
    const response = await api.post('/data/trains/import', formData)
    console.log('列车上传响应:', response)
    // response已经是后端返回的JSON对象，不需要再访问response.data
    options.onSuccess(response || { success: true, message: '导入成功' })
  } catch (error) {
    console.error('列车数据导入错误:', error)
    options.onError(error)
  }
}

const uploadLineStations = async (options) => {
  const file = options.file
  
  // 验证文件类型
  const fileName = file.name.toLowerCase()
  if (!fileName.endsWith('.csv') && !fileName.endsWith('.xlsx') && !fileName.endsWith('.xls')) {
    ElMessage.error('仅支持CSV、XLSX或XLS格式的文件')
    options.onError(new Error('不支持的文件格式'))
    return
  }
  
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    // 不设置Content-Type，让浏览器自动设置正确的boundary
    const response = await api.post('/data/line-stations/import', formData)
    console.log('线路站点上传响应:', response)
    // response已经是后端返回的JSON对象，不需要再访问response.data
    options.onSuccess(response || { success: true, message: '导入成功' })
  } catch (error) {
    console.error('线路站点数据导入错误:', error)
    options.onError(error)
  }
}

const uploadTicketSales = async (options) => {
  const file = options.file
  
  // 验证文件类型
  const fileName = file.name.toLowerCase()
  if (!fileName.endsWith('.csv') && !fileName.endsWith('.xlsx') && !fileName.endsWith('.xls')) {
    ElMessage.error('仅支持CSV、XLSX或XLS格式的文件')
    options.onError(new Error('不支持的文件格式'))
    return
  }
  
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    // 不设置Content-Type，让浏览器自动设置正确的boundary
    const response = await api.post('/data/ticket-sales/import', formData)
    console.log('票务销售上传响应:', response)
    // response已经是后端返回的JSON对象，不需要再访问response.data
    options.onSuccess(response || { success: true, message: '导入成功' })
  } catch (error) {
    console.error('票务销售数据导入错误:', error)
    options.onError(error)
  }
}

// 处理导入成功
const handleImportSuccess = (response, file, fileList) => {
  console.log('导入成功响应:', response); // 调试日志
  // 检查响应是否为期望的格式
  if (response && typeof response === 'object' && response.success !== undefined) {
    if (response.success) {
      ElMessage.success(response.message || '导入成功')
    } else {
      ElMessage.error(response.message || '导入失败')
    }
  } else {
    // 如果响应格式不符合预期，可能是成功响应
    ElMessage.success('导入成功')
  }
}

// 处理导入错误
const handleImportError = (error) => {
  console.error('导入错误详情:', error)
  console.log('完整错误对象:', error)
  // 检查是否有响应信息
  if (error && typeof error === 'object') {
    if (error.response) {
      console.error('响应状态:', error.response.status)
      console.error('响应数据:', error.response.data)
      console.error('响应信息:', error.response)
      ElMessage.error(`导入失败: ${error.response.status} - ${error.response.data?.message || error.response.data || '未知错误'}`)
    } else if (error.request) {
      console.error('请求数据:', error.request)
      ElMessage.error('导入失败: 网络请求错误 - 请检查服务器是否正常运行')
    } else {
      console.error('错误信息:', error.message)
      ElMessage.error(`导入失败: ${error.message || '未知错误'}`)
    }
  } else {
    // 如果错误对象不是预期格式，也显示导入失败
    console.log('非标准错误格式:', error)
    ElMessage.error('导入失败: 非预期的错误格式')
  }
}

// 站点查询相关方法
const searchStations = async () => {
  if (!stationQuery.value.trim()) {
    ElMessage.warning('请输入要搜索的站点名称')
    return
  }
  
  loading.value.stations = true
  try {
    const response = await api.get('/stations/search', {
      params: { name: stationQuery.value }
    })
    queriedStations.value = response
    stationPagination.value.total = response.length
  } catch (error) {
    console.error('站点搜索失败:', error)
    ElMessage.error('站点搜索失败')
  } finally {
    loading.value.stations = false
  }
}

const getAllStations = async () => {
  loading.value.stations = true
  try {
    const response = await api.get('/stations', {
      params: {
        page: stationPagination.value.currentPage - 1,
        size: stationPagination.value.pageSize
      }
    })
    queriedStations.value = response.content || response
    stationPagination.value.total = response.totalElements || response.length || 0
  } catch (error) {
    console.error('获取站点列表失败:', error)
    ElMessage.error('获取站点列表失败')
  } finally {
    loading.value.stations = false
  }
}

const handleStationSizeChange = (size) => {
  stationPagination.value.pageSize = size
  stationPagination.value.currentPage = 1
  getAllStations()
}

const handleStationCurrentChange = (page) => {
  stationPagination.value.currentPage = page
  getAllStations()
}

// 列车查询相关方法
const getAllTrains = async () => {
  loading.value.trains = true
  try {
    const response = await api.get('/trains', {
      params: {
        page: trainPagination.value.currentPage - 1,
        size: trainPagination.value.pageSize
      }
    })
    queriedTrains.value = response.content || response
    trainPagination.value.total = response.totalElements || response.length || 0
  } catch (error) {
    console.error('获取列车列表失败:', error)
    ElMessage.error('获取列车列表失败')
  } finally {
    loading.value.trains = false
  }
}

const handleTrainSizeChange = (size) => {
  trainPagination.value.pageSize = size
  trainPagination.value.currentPage = 1
  getAllTrains()
}

const handleTrainCurrentChange = (page) => {
  trainPagination.value.currentPage = page
  getAllTrains()
}

// 线路站点查询相关方法
const getLineStationsByLineId = async () => {
  if (!lineIdQuery.value.trim()) {
    ElMessage.warning('请输入线路ID')
    return
  }
  
  loading.value.lineStations = true
  try {
    const response = await api.get(`/line-stations/line/${lineIdQuery.value}`)
    queriedLineStations.value = response
    lineStationPagination.value.total = response.length
  } catch (error) {
    console.error('按线路查询站点失败:', error)
    ElMessage.error('按线路查询站点失败')
  } finally {
    loading.value.lineStations = false
  }
}

const getAllLineStations = async () => {
  loading.value.lineStations = true
  try {
    const response = await api.get('/line-stations', {
      params: {
        page: lineStationPagination.value.currentPage - 1,
        size: lineStationPagination.value.pageSize
      }
    })
    queriedLineStations.value = response.content || response
    lineStationPagination.value.total = response.totalElements || response.length || 0
  } catch (error) {
    console.error('获取线路站点列表失败:', error)
    ElMessage.error('获取线路站点列表失败')
  } finally {
    loading.value.lineStations = false
  }
}

const handleLineStationSizeChange = (size) => {
  lineStationPagination.value.pageSize = size
  lineStationPagination.value.currentPage = 1
  getAllLineStations()
}

const handleLineStationCurrentChange = (page) => {
  lineStationPagination.value.currentPage = page
  getAllLineStations()
}

// 票务销售查询相关方法
const getTicketSalesByDateRange = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    ElMessage.warning('请选择日期范围')
    return
  }
  
  const [startDate, endDate] = dateRange.value
  
  loading.value.ticketSales = true
  try {
    const response = await api.get('/ticket-sales/date-range', {
      params: {
        startDate,
        endDate
      }
    })
    queriedTicketSales.value = response
    ticketSalePagination.value.total = response.length
  } catch (error) {
    console.error('按日期范围查询票务销售失败:', error)
    ElMessage.error('按日期范围查询票务销售失败')
  } finally {
    loading.value.ticketSales = false
  }
}

const getAllTicketSales = async () => {
  loading.value.ticketSales = true
  try {
    const response = await api.get('/ticket-sales', {
      params: {
        page: ticketSalePagination.value.currentPage - 1,
        size: ticketSalePagination.value.pageSize
      }
    })
    queriedTicketSales.value = response.content || response
    ticketSalePagination.value.total = response.totalElements || response.length || 0
  } catch (error) {
    console.error('获取票务销售列表失败:', error)
    ElMessage.error('获取票务销售列表失败')
  } finally {
    loading.value.ticketSales = false
  }
}

const handleTicketSaleSizeChange = (size) => {
  ticketSalePagination.value.pageSize = size
  ticketSalePagination.value.currentPage = 1
  getAllTicketSales()
}

const handleTicketSaleCurrentChange = (page) => {
  ticketSalePagination.value.currentPage = page
  getAllTicketSales()
}

</script>

<style scoped>
.data-import-container {
  padding: 20px;
}

.description {
  color: #606266;
  margin-bottom: 20px;
}

.import-card {
  margin-top: 20px;
}

.import-section {
  padding: 20px 0;
}

.import-section h3 {
  margin-bottom: 10px;
  color: #303133;
}

.import-section p {
  color: #909399;
  margin-bottom: 20px;
  font-size: 14px;
}

.upload-demo {
  margin-top: 20px;
}

.el-upload__tip {
  color: #909399;
  font-size: 12px;
  margin-top: 7px;
}

.query-section {
  padding: 20px 0;
}

.query-section .el-input {
  margin-bottom: 20px;
}

.query-section .el-button {
  margin-bottom: 20px;
}

.query-section .el-date-picker {
  margin-bottom: 20px;
}
</style>