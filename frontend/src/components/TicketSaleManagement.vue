<template>
  <div class="ticket-sale-management">
    <h2>票务管理</h2>
    
    <el-card style="margin-bottom: 20px;">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="运行日期">
          <el-date-picker
            v-model="searchForm.operationDate"
            type="date"
            placeholder="选择运行日期"
            value-format="YYYYMMDD"
          />
        </el-form-item>
        <el-form-item label="站点ID">
          <el-input v-model="searchForm.stationId" placeholder="请输入站点ID" />
        </el-form-item>
        <el-form-item label="列车ID">
          <el-input v-model="searchForm.trainId" placeholder="请输入列车ID" />
        </el-form-item>
        <el-form-item label="线路ID">
          <el-input v-model="searchForm.lineId" placeholder="请输入线路ID" />
        </el-form-item>
        <el-form-item label="上客量">
          <el-input v-model="searchForm.boardingCount" placeholder="请输入上客量" />
        </el-form-item>
        <el-form-item label="收入">
          <el-input v-model="searchForm.revenue" placeholder="请输入收入" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchTicketSales">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="openAddDialog">新增票务</el-button>
          <el-button type="primary" @click="importExcel">导入</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-table :data="ticketSales" style="width: 100%" v-loading="loading" max-height="500">
      <el-table-column prop="id" label="序号" width="100" fixed="left" />
      <el-table-column prop="lineId" label="线路ID" width="100" />
      <el-table-column prop="trainId" label="列车ID" width="100" />
      <el-table-column prop="stationId" label="站点ID" width="100" />
      <el-table-column prop="operationDate" label="运行日期" width="120" />
      <el-table-column prop="arrivalTime" label="到达时间" width="100" />
      <el-table-column prop="departureTime" label="出发时间" width="100" />
      <el-table-column prop="boardingCount" label="上客量" width="100" />
      <el-table-column prop="alightingCount" label="下客量" width="100" />
      <el-table-column prop="ticketType" label="车票类型" width="120" />
      <el-table-column prop="ticketPrice" label="车票价格" width="100" />
      <el-table-column prop="seatTypeCode" label="座位类型" width="120" />
      <el-table-column prop="revenue" label="收入" width="100" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="editTicketSale(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteTicketSale(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pagination.currentPage"
      :page-sizes="[10, 20, 50, 100]"
      :page-size="pagination.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="pagination.total"
      style="margin-top: 20px; text-align: right;"
    />
    
    <!-- 新增/编辑票务对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="ticketSaleForm" :rules="ticketSaleRules" ref="ticketSaleFormRef" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="序号" prop="id">
              <el-input v-model="ticketSaleForm.id" :disabled="dialogType === 'edit'" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="线路ID" prop="lineId">
              <el-input v-model="ticketSaleForm.lineId" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="列车ID" prop="trainId">
              <el-input v-model="ticketSaleForm.trainId" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="站点ID" prop="stationId">
              <el-input v-model="ticketSaleForm.stationId" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="运行日期" prop="operationDate">
              <el-input v-model="ticketSaleForm.operationDate" placeholder="格式：YYYYMMDD" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到达时间" prop="arrivalTime">
              <el-input v-model="ticketSaleForm.arrivalTime" placeholder="格式：HH:MM" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出发时间" prop="departureTime">
              <el-input v-model="ticketSaleForm.departureTime" placeholder="格式：HH:MM" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="上客量" prop="boardingCount">
              <el-input-number v-model="ticketSaleForm.boardingCount" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下客量" prop="alightingCount">
              <el-input-number v-model="ticketSaleForm.alightingCount" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车票类型" prop="ticketType">
              <el-input v-model="ticketSaleForm.ticketType" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车票价格" prop="ticketPrice">
              <el-input-number v-model="ticketSaleForm.ticketPrice" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="座位类型" prop="seatTypeCode">
              <el-input v-model="ticketSaleForm.seatTypeCode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收入" prop="revenue">
              <el-input-number v-model="ticketSaleForm.revenue" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveTicketSale">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- Excel导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="导入票务数据" width="500px">
      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :on-change="handleFileChange"
        :file-list="fileList"
        accept=".xlsx,.xls,.csv"
        :limit="1"
      >
        <template #trigger>
          <el-button type="primary">选择文件</el-button>
        </template>
        <el-button style="margin-left: 10px;" type="success" @click="submitUpload">
          上传到服务器
        </el-button>
        <template #tip>
          <div class="el-upload__tip">
            可上传xlsx/xls/csv文件，且不超过50MB
          </div>
        </template>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

export default {
  name: 'TicketSaleManagement',
  setup() {
    const ticketSales = ref([])
    const loading = ref(false)
    const searchForm = ref({
      operationDate: '',
      stationId: '',
      trainId: '',
      lineId: '',
      boardingCount: '',
      revenue: ''
    })
    
    const dialogVisible = ref(false)
    const dialogType = ref('add') // 'add' or 'edit'
    const dialogTitle = ref('新增票务')
    const ticketSaleForm = ref({
      id: null,
      lineId: null,
      trainId: null,
      stationId: null,
      operationDate: '',
      arrivalTime: '',
      departureTime: '',
      boardingCount: 0,
      alightingCount: 0,
      ticketType: '',
      ticketPrice: 0,
      seatTypeCode: '',
      revenue: 0
    })
    
    const ticketSaleRules = {
      id: [
        { required: true, message: '请输入序号', trigger: 'blur' }
      ],
      lineId: [
        { required: true, message: '请输入线路ID', trigger: 'blur' }
      ],
      trainId: [
        { required: true, message: '请输入列车ID', trigger: 'blur' }
      ],
      stationId: [
        { required: true, message: '请输入站点ID', trigger: 'blur' }
      ]
    }
    
    const pagination = ref({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    const importDialogVisible = ref(false)
    const fileList = ref([])
    
    // 获取票务列表
    const getTicketSales = async () => {
      loading.value = true
      try {
        // 调用实际的API获取票务列表，带分页参数
        const response = await api.get('/ticket-sales', {
          params: {
            page: pagination.value.currentPage - 1, // 后端通常使用0基索引
            size: pagination.value.pageSize
          }
        })
        ticketSales.value = response.content || response
        pagination.value.total = response.totalElements || response.length
      } catch (error) {
        ElMessage.error('获取票务列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 搜索票务
    const searchTicketSales = async () => {
      // 重置到第一页
      pagination.value.currentPage = 1
      loading.value = true
      try {
        const response = await api.get('/ticket-sales/search/advanced', {
          params: {
            stationId: searchForm.value.stationId && searchForm.value.stationId.trim() !== '' ? parseInt(searchForm.value.stationId) : null,
            trainId: searchForm.value.trainId && searchForm.value.trainId.trim() !== '' ? parseInt(searchForm.value.trainId) : null,
            operationDate: searchForm.value.operationDate && searchForm.value.operationDate.trim() !== '' ? searchForm.value.operationDate : null,
            lineId: searchForm.value.lineId && searchForm.value.lineId.trim() !== '' ? parseInt(searchForm.value.lineId) : null,
            boardingCount: searchForm.value.boardingCount && searchForm.value.boardingCount.trim() !== '' ? parseFloat(searchForm.value.boardingCount) : null,
            revenue: searchForm.value.revenue && searchForm.value.revenue.trim() !== '' ? parseFloat(searchForm.value.revenue) : null,
            page: 0, // 搜索时从第一页开始
            size: pagination.value.pageSize
          }
        })
        ticketSales.value = response.content || response
        // 假设后端返回了总数，如果没有则使用response.length
        pagination.value.total = response.totalElements || response.length || response.content?.length || response.length
      } catch (error) {
        ElMessage.error('搜索票务失败')
      } finally {
        loading.value = false
      }
    }
    
    // 重置搜索
    const resetSearch = () => {
      searchForm.value.operationDate = ''
      searchForm.value.stationId = ''
      searchForm.value.trainId = ''
      searchForm.value.lineId = ''
      searchForm.value.boardingCount = ''
      searchForm.value.revenue = ''
      // 重置分页
      pagination.value.currentPage = 1
      getTicketSales()
    }
    
    // 打开新增对话框
    const openAddDialog = () => {
      dialogType.value = 'add'
      dialogTitle.value = '新增票务'
      ticketSaleForm.value = {
        id: null,
        lineId: null,
        trainId: null,
        stationId: null,
        operationDate: '',
        arrivalTime: '',
        departureTime: '',
        boardingCount: 0,
        alightingCount: 0,
        ticketType: '',
        ticketPrice: 0,
        seatTypeCode: '',
        revenue: 0
      }
      dialogVisible.value = true
    }
    
    // 编辑票务
    const editTicketSale = (row) => {
      dialogType.value = 'edit'
      dialogTitle.value = '编辑票务'
      ticketSaleForm.value = { ...row }
      dialogVisible.value = true
    }
    
    // 保存票务
    const saveTicketSale = async () => {
      try {
        if (dialogType.value === 'add') {
          await api.post('/ticket-sales', ticketSaleForm.value)
          ElMessage.success('新增票务成功')
        } else {
          await api.put(`/ticket-sales/${ticketSaleForm.value.id}`, ticketSaleForm.value)
          ElMessage.success('更新票务成功')
        }
        dialogVisible.value = false
        getTicketSales()
      } catch (error) {
        ElMessage.error('保存票务失败: ' + error.message)
      }
    }
    
    // 删除票务
    const deleteTicketSale = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除该票务记录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await api.delete(`/ticket-sales/${id}`)
        ElMessage.success('删除票务成功')
        getTicketSales()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除票务失败: ' + error.message)
        }
      }
    }
    
    // 导入Excel
    const importExcel = () => {
      importDialogVisible.value = true
      fileList.value = []
    }
    
    // 处理文件选择
    const handleFileChange = (file, files) => {
      fileList.value = [file]
    }
    
    // 提交上传
    const submitUpload = async () => {
      if (fileList.value.length === 0) {
        ElMessage.warning('请选择文件')
        return
      }
      
      const formData = new FormData()
      formData.append('file', fileList.value[0].raw)
      
      try {
        // 不设置Content-Type，让浏览器自动设置正确的boundary
        const response = await api.post('/data/ticket-sales/import', formData)
        
        
        if (response.success) {
          ElMessage.success(response.message)
          importDialogVisible.value = false
          getTicketSales()
        } else {
          ElMessage.error(response.message)
        }
      } catch (error) {
        ElMessage.error('上传失败')
      }
    }
    
    // 分页处理
    // 用于带搜索条件的分页查询
    const getTicketSalesWithSearch = async () => {
      loading.value = true
      try {
        const response = await api.get('/ticket-sales/search/advanced', {
          params: {
            stationId: searchForm.value.stationId && searchForm.value.stationId.trim() !== '' ? parseInt(searchForm.value.stationId) : null,
            trainId: searchForm.value.trainId && searchForm.value.trainId.trim() !== '' ? parseInt(searchForm.value.trainId) : null,
            operationDate: searchForm.value.operationDate && searchForm.value.operationDate.trim() !== '' ? searchForm.value.operationDate : null,
            lineId: searchForm.value.lineId && searchForm.value.lineId.trim() !== '' ? parseInt(searchForm.value.lineId) : null,
            boardingCount: searchForm.value.boardingCount && searchForm.value.boardingCount.trim() !== '' ? parseFloat(searchForm.value.boardingCount) : null,
            revenue: searchForm.value.revenue && searchForm.value.revenue.trim() !== '' ? parseFloat(searchForm.value.revenue) : null,
            page: pagination.value.currentPage - 1,
            size: pagination.value.pageSize
          }
        })
        ticketSales.value = response.content || response
        // 假设后端返回了总数，如果没有则使用response.length
        pagination.value.total = response.totalElements || response.length || response.content?.length || response.length
      } catch (error) {
        ElMessage.error('获取票务列表失败')
      } finally {
        loading.value = false
      }
    }
    
    const handleSizeChange = (size) => {
      pagination.value.pageSize = size
      // 如果当前有搜索条件，则使用带搜索条件的查询，否则使用普通查询
      if (hasSearchCondition()) {
        getTicketSalesWithSearch()
      } else {
        getTicketSales()
      }
    }
    
    const handleCurrentChange = (page) => {
      pagination.value.currentPage = page
      // 如果当前有搜索条件，则使用带搜索条件的查询，否则使用普通查询
      if (hasSearchCondition()) {
        getTicketSalesWithSearch()
      } else {
        getTicketSales()
      }
    }
    
    // 检查是否有搜索条件
    const hasSearchCondition = () => {
      return (searchForm.value.stationId && searchForm.value.stationId.trim() !== '') ||
             (searchForm.value.trainId && searchForm.value.trainId.trim() !== '') ||
             (searchForm.value.operationDate && searchForm.value.operationDate.trim() !== '') ||
             (searchForm.value.lineId && searchForm.value.lineId.trim() !== '') ||
             (searchForm.value.boardingCount && searchForm.value.boardingCount.trim() !== '') ||
             (searchForm.value.revenue && searchForm.value.revenue.trim() !== '')
    }
    
    onMounted(() => {
      // 初始化时设置分页信息并加载第一页数据
      pagination.value = {
        currentPage: 1,
        pageSize: 10,
        total: 0
      }
      getTicketSales()
    })
    
    return {
      ticketSales,
      loading,
      searchForm,
      dialogVisible,
      dialogType,
      dialogTitle,
      ticketSaleForm,
      ticketSaleRules,
      pagination,
      importDialogVisible,
      fileList,
      searchTicketSales,
      resetSearch,
      openAddDialog,
      editTicketSale,
      saveTicketSale,
      deleteTicketSale,
      importExcel,
      handleFileChange,
      submitUpload,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.ticket-sale-management {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.dialog-footer {
  text-align: right;
}
</style>