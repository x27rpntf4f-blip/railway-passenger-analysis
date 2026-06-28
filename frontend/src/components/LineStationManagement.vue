<template>
  <div class="line-station-management">
    <h2>线路站点管理</h2>
    
    <el-card style="margin-bottom: 20px;">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="线路ID">
          <el-input v-model="searchForm.lineId" placeholder="请输入线路ID" />
        </el-form-item>
        <el-form-item label="站点ID">
          <el-input v-model="searchForm.stationId" placeholder="请输入站点ID" />
        </el-form-item>
        <el-form-item label="站间距离">
          <el-input v-model="searchForm.distance" placeholder="请输入站间距离" />
        </el-form-item>
        <el-form-item label="是否停靠">
          <el-select v-model="searchForm.stopFlag" placeholder="请选择是否停靠" clearable>
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchLineStations">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="openAddDialog">新增线路站点</el-button>
          <el-button type="primary" @click="importExcel">导入</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-table :data="lineStations" style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="lineId" label="线路ID" width="100" />
      <el-table-column prop="stationId" label="站点ID" width="100" />
      <el-table-column prop="lineStationId" label="线路站点ID" width="120" />
      <el-table-column prop="distance" label="站间距离" width="100" />
      <el-table-column prop="stopFlag" label="是否停靠" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.stopFlag === 1 ? 'success' : 'info'">
            {{ scope.row.stopFlag === 1 ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="editLineStation(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteLineStation(scope.row.id)">删除</el-button>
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
    
    <!-- 新增/编辑线路站点对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="lineStationForm" :rules="lineStationRules" ref="lineStationFormRef" label-width="120px">
        <el-form-item label="线路ID" prop="lineId">
          <el-input v-model="lineStationForm.lineId" />
        </el-form-item>
        <el-form-item label="站点ID" prop="stationId">
          <el-input v-model="lineStationForm.stationId" />
        </el-form-item>
        <el-form-item label="线路站点ID" prop="lineStationId">
          <el-input v-model="lineStationForm.lineStationId" />
        </el-form-item>
        <el-form-item label="站间距离" prop="distance">
          <el-input-number v-model="lineStationForm.distance" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="是否停靠" prop="stopFlag">
          <el-switch
            v-model="lineStationForm.stopFlag"
            :active-value="1"
            :inactive-value="0"
            active-text="是"
            inactive-text="否"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveLineStation">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- Excel导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="导入线路站点数据" width="500px">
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
  name: 'LineStationManagement',
  setup() {
    const lineStations = ref([])
    const loading = ref(false)
    const searchForm = ref({
      lineId: '',
      stationId: '',
      distance: '',
      stopFlag: ''
    })
    
    const dialogVisible = ref(false)
    const dialogType = ref('add') // 'add' or 'edit'
    const dialogTitle = ref('新增线路站点')
    const lineStationForm = ref({
      id: null,
      lineId: null,
      stationId: null,
      lineStationId: null,
      distance: 0,
      stopFlag: 1
    })
    
    const lineStationRules = {
      lineId: [
        { required: true, message: '请输入线路ID', trigger: 'blur' }
      ],
      stationId: [
        { required: true, message: '请输入站点ID', trigger: 'blur' }
      ],
      lineStationId: [
        { required: true, message: '请输入线路站点ID', trigger: 'blur' }
      ]
    }
    
    const pagination = ref({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    const importDialogVisible = ref(false)
    const fileList = ref([])
    
    // 获取线路站点列表
    const getLineStations = async () => {
      loading.value = true
      try {
        // 调用实际的API获取线路站点列表，带分页参数
        const response = await api.get('/line-stations', {
          params: {
            page: pagination.value.currentPage - 1, // 后端通常使用0基索引
            size: pagination.value.pageSize
          }
        })
        lineStations.value = response.content || response
        pagination.value.total = response.totalElements || response.length
      } catch (error) {
        ElMessage.error('获取线路站点列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 搜索线路站点
    const searchLineStations = async () => {
      // 重置到第一页
      pagination.value.currentPage = 1
      loading.value = true
      try {
        const response = await api.get('/line-stations/search/advanced', {
          params: {
            lineId: searchForm.value.lineId ? parseInt(searchForm.value.lineId) : null,
            stationId: searchForm.value.stationId ? parseInt(searchForm.value.stationId) : null,
            distance: searchForm.value.distance ? parseFloat(searchForm.value.distance) : null,
            stopFlag: searchForm.value.stopFlag !== '' ? parseInt(searchForm.value.stopFlag) : null,
            page: 0, // 搜索时从第一页开始
            size: pagination.value.pageSize
          }
        })
        lineStations.value = response.content || response
        // 假设后端返回了总数，如果没有则使用response.length
        pagination.value.total = response.totalElements || response.length || response.content?.length || response.length
      } catch (error) {
        ElMessage.error('搜索线路站点失败')
      } finally {
        loading.value = false
      }
    }
    
    // 重置搜索
    const resetSearch = () => {
      searchForm.value.lineId = ''
      searchForm.value.stationId = ''
      searchForm.value.distance = ''
      searchForm.value.stopFlag = ''
      // 重置分页
      pagination.value.currentPage = 1
      getLineStations()
    }
    
    // 打开新增对话框
    const openAddDialog = () => {
      dialogType.value = 'add'
      dialogTitle.value = '新增线路站点'
      lineStationForm.value = {
        id: null,
        lineId: null,
        stationId: null,
        lineStationId: null,
        distance: 0,
        stopFlag: 1
      }
      dialogVisible.value = true
    }
    
    // 编辑线路站点
    const editLineStation = (row) => {
      dialogType.value = 'edit'
      dialogTitle.value = '编辑线路站点'
      lineStationForm.value = { ...row }
      dialogVisible.value = true
    }
    
    // 保存线路站点
    const saveLineStation = async () => {
      try {
        if (dialogType.value === 'add') {
          await api.post('/line-stations', lineStationForm.value)
          ElMessage.success('新增线路站点成功')
        } else {
          await api.put(`/line-stations/${lineStationForm.value.id}`, lineStationForm.value)
          ElMessage.success('更新线路站点成功')
        }
        dialogVisible.value = false
        getLineStations()
      } catch (error) {
        ElMessage.error('保存线路站点失败: ' + error.message)
      }
    }
    
    // 删除线路站点
    const deleteLineStation = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除该线路站点吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await api.delete(`/line-stations/${id}`)
        ElMessage.success('删除线路站点成功')
        getLineStations()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除线路站点失败: ' + error.message)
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
        const response = await api.post('/data/line-stations/import', formData)
        
        
        if (response.success) {
          ElMessage.success(response.message)
          importDialogVisible.value = false
          getLineStations()
        } else {
          ElMessage.error(response.message)
        }
      } catch (error) {
        ElMessage.error('上传失败')
      }
    }
    
    // 用于带搜索条件的分页查询
    const getLineStationsWithSearch = async () => {
      loading.value = true
      try {
        const response = await api.get('/line-stations/search/advanced', {
          params: {
            lineId: searchForm.value.lineId ? parseInt(searchForm.value.lineId) : null,
            stationId: searchForm.value.stationId ? parseInt(searchForm.value.stationId) : null,
            distance: searchForm.value.distance ? parseFloat(searchForm.value.distance) : null,
            stopFlag: searchForm.value.stopFlag !== '' ? parseInt(searchForm.value.stopFlag) : null,
            page: pagination.value.currentPage - 1,
            size: pagination.value.pageSize
          }
        })
        lineStations.value = response.content || response
        // 假设后端返回了总数，如果没有则使用response.length
        pagination.value.total = response.totalElements || response.length || response.content?.length || response.length
      } catch (error) {
        ElMessage.error('获取线路站点列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 检查是否有搜索条件
    const hasSearchCondition = () => {
      return (searchForm.value.lineId && searchForm.value.lineId.trim() !== '') ||
             (searchForm.value.stationId && searchForm.value.stationId.trim() !== '') ||
             (searchForm.value.distance && searchForm.value.distance.trim() !== '') ||
             (searchForm.value.stopFlag !== '')
    }
    
    // 分页处理
    const handleSizeChange = (size) => {
      pagination.value.pageSize = size
      // 如果当前有搜索条件，则使用带搜索条件的查询，否则使用普通查询
      if (hasSearchCondition()) {
        getLineStationsWithSearch()
      } else {
        getLineStations()
      }
    }
    
    const handleCurrentChange = (page) => {
      pagination.value.currentPage = page
      // 如果当前有搜索条件，则使用带搜索条件的查询，否则使用普通查询
      if (hasSearchCondition()) {
        getLineStationsWithSearch()
      } else {
        getLineStations()
      }
    }
    
    onMounted(() => {
      getLineStations()
    })
    
    return {
      lineStations,
      loading,
      searchForm,
      dialogVisible,
      dialogType,
      dialogTitle,
      lineStationForm,
      lineStationRules,
      pagination,
      importDialogVisible,
      fileList,
      searchLineStations,
      resetSearch,
      openAddDialog,
      editLineStation,
      saveLineStation,
      deleteLineStation,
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
.line-station-management {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.dialog-footer {
  text-align: right;
}
</style>