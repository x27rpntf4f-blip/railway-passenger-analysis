<template>
  <div class="station-management">
    <h2>站点管理</h2>
    
    <el-card style="margin-bottom: 20px;">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="站点名称">
          <el-input v-model="searchForm.name" placeholder="请输入站点名称" />
        </el-form-item>
        <el-form-item label="站点代码">
          <el-input v-model="searchForm.code" placeholder="请输入站点代码" />
        </el-form-item>
        <el-form-item label="电报码">
          <el-input v-model="searchForm.telecode" placeholder="请输入电报码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchStations">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="openAddDialog">新增站点</el-button>
          <el-button type="primary" @click="importExcel">导入</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-table :data="stations" style="width: 100%" v-loading="loading">
      <el-table-column prop="stationId" label="站点ID" width="100" />
      <el-table-column prop="stationName" label="站点名称" width="150" />
      <el-table-column prop="stationCode" label="站点Code" width="120" />
      <el-table-column prop="stationTelecode" label="电报码" width="120" />
      <el-table-column prop="abbreviation" label="简称" width="80" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="editStation(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteStation(scope.row.stationId)">删除</el-button>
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
    
    <!-- 新增/编辑站点对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="stationForm" :rules="stationRules" ref="stationFormRef" label-width="120px">
        <el-form-item label="站点ID" prop="stationId">
          <el-input v-model="stationForm.stationId" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="站点名称" prop="stationName">
          <el-input v-model="stationForm.stationName" />
        </el-form-item>
        <el-form-item label="站点Code" prop="stationCode">
          <el-input v-model="stationForm.stationCode" />
        </el-form-item>
        <el-form-item label="电报码" prop="stationTelecode">
          <el-input v-model="stationForm.stationTelecode" />
        </el-form-item>
        <el-form-item label="简称" prop="abbreviation">
          <el-input v-model="stationForm.abbreviation" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveStation">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- Excel导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="导入站点数据" width="500px">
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
  name: 'StationManagement',
  setup() {
    const stations = ref([])
    const loading = ref(false)
    const searchForm = ref({
      name: '',
      code: '',
      telecode: ''
    })
    
    const dialogVisible = ref(false)
    const dialogType = ref('add') // 'add' or 'edit'
    const dialogTitle = ref('新增站点')
    const stationForm = ref({
      stationId: null,
      stationName: '',
      stationCode: null,
      stationTelecode: '',
      abbreviation: ''
    })
    
    const stationRules = {
      stationId: [
        { required: true, message: '请输入站点ID', trigger: 'blur' }
      ],
      stationName: [
        { required: true, message: '请输入站点名称', trigger: 'blur' }
      ]
    }
    
    const pagination = ref({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    const importDialogVisible = ref(false)
    const fileList = ref([])
    
    // 获取站点列表
    const getStations = async () => {
      loading.value = true
      try {
        // 调用实际的API获取站点列表，带分页参数
        const response = await api.get('/stations', {
          params: {
            page: pagination.value.currentPage - 1, // 后端通常使用0基索引
            size: pagination.value.pageSize
          }
        })
        stations.value = response.content || response
        pagination.value.total = response.totalElements || response.length
      } catch (error) {
        ElMessage.error('获取站点列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 搜索站点
    const searchStations = async () => {
      // 重置到第一页
      pagination.value.currentPage = 1
      loading.value = true
      try {
        const response = await api.get('/stations/search/advanced', {
          params: {
            name: searchForm.value.name || null,
            code: searchForm.value.code || null,
            telecode: searchForm.value.telecode || null,
            page: 0, // 搜索时从第一页开始
            size: pagination.value.pageSize
          }
        })
        stations.value = response.content || response
        // 假设后端返回了总数，如果没有则使用response.length
        pagination.value.total = response.totalElements || response.length || response.content?.length || response.length
      } catch (error) {
        ElMessage.error('搜索站点失败')
      } finally {
        loading.value = false
      }
    }
    
    // 重置搜索
    const resetSearch = () => {
      searchForm.value.name = ''
      searchForm.value.code = ''
      searchForm.value.telecode = ''
      // 重置分页
      pagination.value.currentPage = 1
      getStations()
    }
    
    // 打开新增对话框
    const openAddDialog = () => {
      dialogType.value = 'add'
      dialogTitle.value = '新增站点'
      stationForm.value = {
        stationId: null,
        stationName: '',
        stationCode: null,
        stationTelecode: '',
        abbreviation: ''
      }
      dialogVisible.value = true
    }
    
    // 编辑站点
    const editStation = (row) => {
      dialogType.value = 'edit'
      dialogTitle.value = '编辑站点'
      stationForm.value = { ...row }
      dialogVisible.value = true
    }
    
    // 保存站点
    const saveStation = async () => {
      try {
        if (dialogType.value === 'add') {
          await api.post('/stations', stationForm.value)
          ElMessage.success('新增站点成功')
        } else {
          await api.put(`/stations/${stationForm.value.stationId}`, stationForm.value)
          ElMessage.success('更新站点成功')
        }
        dialogVisible.value = false
        getStations()
      } catch (error) {
        ElMessage.error('保存站点失败: ' + error.message)
      }
    }
    
    // 删除站点
    const deleteStation = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除该站点吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await api.delete(`/stations/${id}`)
        ElMessage.success('删除站点成功')
        getStations()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除站点失败: ' + error.message)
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
        const response = await api.post('/data/stations/import', formData)
        
        
        if (response.success) {
          ElMessage.success(response.message)
          importDialogVisible.value = false
          getStations()
        } else {
          ElMessage.error(response.message)
        }
      } catch (error) {
        ElMessage.error('上传失败')
      }
    }
    
    // 用于带搜索条件的分页查询
    const getStationsWithSearch = async () => {
      loading.value = true
      try {
        const response = await api.get('/stations/search/advanced', {
          params: {
            name: searchForm.value.name || null,
            code: searchForm.value.code || null,
            telecode: searchForm.value.telecode || null,
            page: pagination.value.currentPage - 1,
            size: pagination.value.pageSize
          }
        })
        stations.value = response.content || response
        // 假设后端返回了总数，如果没有则使用response.length
        pagination.value.total = response.totalElements || response.length || response.content?.length || response.length
      } catch (error) {
        ElMessage.error('获取站点列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 检查是否有搜索条件
    const hasSearchCondition = () => {
      return (searchForm.value.name && searchForm.value.name.trim() !== '') ||
             (searchForm.value.code && searchForm.value.code.trim() !== '') ||
             (searchForm.value.telecode && searchForm.value.telecode.trim() !== '')
    }
    
    // 分页处理
    const handleSizeChange = (size) => {
      pagination.value.pageSize = size
      // 如果当前有搜索条件，则使用带搜索条件的查询，否则使用普通查询
      if (hasSearchCondition()) {
        getStationsWithSearch()
      } else {
        getStations()
      }
    }
    
    const handleCurrentChange = (page) => {
      pagination.value.currentPage = page
      // 如果当前有搜索条件，则使用带搜索条件的查询，否则使用普通查询
      if (hasSearchCondition()) {
        getStationsWithSearch()
      } else {
        getStations()
      }
    }
    
    onMounted(() => {
      getStations()
    })
    
    return {
      stations,
      loading,
      searchForm,
      dialogVisible,
      dialogType,
      dialogTitle,
      stationForm,
      stationRules,
      pagination,
      importDialogVisible,
      fileList,
      searchStations,
      resetSearch,
      openAddDialog,
      editStation,
      saveStation,
      deleteStation,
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
.station-management {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.dialog-footer {
  text-align: right;
}
</style>