<template>
  <div class="train-management">
    <h2>列车管理</h2>
    
    <el-card style="margin-bottom: 20px;">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="列车代码">
          <el-input v-model="searchForm.code" placeholder="请输入列车代码" />
        </el-form-item>
        <el-form-item label="列车运量">
          <el-input v-model="searchForm.capacity" placeholder="请输入列车运量" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchTrains">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="openAddDialog">新增列车</el-button>
          <el-button type="primary" @click="importExcel">导入</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-table :data="trains" style="width: 100%" v-loading="loading">
      <el-table-column prop="trainId" label="列车ID" width="100" />
      <el-table-column prop="trainCode" label="列车代码" width="150" />
      <el-table-column prop="capacity" label="列车运量" width="120" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="editTrain(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteTrain(scope.row.trainId)">删除</el-button>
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
    
    <!-- 新增/编辑列车对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="trainForm" :rules="trainRules" ref="trainFormRef" label-width="120px">
        <el-form-item label="列车ID" prop="trainId">
          <el-input v-model="trainForm.trainId" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="列车代码" prop="trainCode">
          <el-input v-model="trainForm.trainCode" />
        </el-form-item>
        <el-form-item label="列车运量" prop="capacity">
          <el-input-number v-model="trainForm.capacity" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveTrain">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- Excel导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="导入列车数据" width="500px">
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
  name: 'TrainManagement',
  setup() {
    const trains = ref([])
    const loading = ref(false)
    const searchForm = ref({
      code: '',
      capacity: ''
    })
    
    const dialogVisible = ref(false)
    const dialogType = ref('add') // 'add' or 'edit'
    const dialogTitle = ref('新增列车')
    const trainForm = ref({
      trainId: null,
      trainCode: '',
      capacity: null
    })
    
    const trainRules = {
      trainId: [
        { required: true, message: '请输入列车ID', trigger: 'blur' }
      ],
      trainCode: [
        { required: true, message: '请输入列车代码', trigger: 'blur' }
      ],
      capacity: [
        { required: true, message: '请输入列车运量', trigger: 'blur' }
      ]
    }
    
    const pagination = ref({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    const importDialogVisible = ref(false)
    const fileList = ref([])
    
    // 获取列车列表
    const getTrains = async () => {
      loading.value = true
      try {
        // 调用实际的API获取列车列表，带分页参数
        const response = await api.get('/trains', {
          params: {
            page: pagination.value.currentPage - 1, // 后端通常使用0基索引
            size: pagination.value.pageSize
          }
        })
        trains.value = response.content || response
        pagination.value.total = response.totalElements || response.length
      } catch (error) {
        ElMessage.error('获取列车列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 搜索列车
    const searchTrains = async () => {
      // 重置到第一页
      pagination.value.currentPage = 1
      loading.value = true
      try {
        const response = await api.get('/trains/search/advanced', {
          params: {
            code: searchForm.value.code || null,
            capacity: searchForm.value.capacity ? parseFloat(searchForm.value.capacity) : null,
            page: 0, // 搜索时从第一页开始
            size: pagination.value.pageSize
          }
        })
        trains.value = response.content || response
        // 假设后端返回了总数，如果没有则使用response.length
        pagination.value.total = response.totalElements || response.length || response.content?.length || response.length
      } catch (error) {
        ElMessage.error('搜索列车失败')
      } finally {
        loading.value = false
      }
    }
    
    // 重置搜索
    const resetSearch = () => {
      searchForm.value.code = ''
      searchForm.value.capacity = ''
      // 重置分页
      pagination.value.currentPage = 1
      getTrains()
    }
    
    // 打开新增对话框
    const openAddDialog = () => {
      dialogType.value = 'add'
      dialogTitle.value = '新增列车'
      trainForm.value = {
        trainId: null,
        trainCode: '',
        capacity: null
      }
      dialogVisible.value = true
    }
    
    // 编辑列车
    const editTrain = (row) => {
      dialogType.value = 'edit'
      dialogTitle.value = '编辑列车'
      trainForm.value = { ...row }
      dialogVisible.value = true
    }
    
    // 保存列车
    const saveTrain = async () => {
      try {
        if (dialogType.value === 'add') {
          await api.post('/trains', trainForm.value)
          ElMessage.success('新增列车成功')
        } else {
          await api.put(`/trains/${trainForm.value.trainId}`, trainForm.value)
          ElMessage.success('更新列车成功')
        }
        dialogVisible.value = false
        getTrains()
      } catch (error) {
        ElMessage.error('保存列车失败: ' + error.message)
      }
    }
    
    // 删除列车
    const deleteTrain = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除该列车吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await api.delete(`/trains/${id}`)
        ElMessage.success('删除列车成功')
        getTrains()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除列车失败: ' + error.message)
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
        const response = await api.post('/data/trains/import', formData)
        
        
        if (response.success) {
          ElMessage.success(response.message)
          importDialogVisible.value = false
          getTrains()
        } else {
          ElMessage.error(response.message)
        }
      } catch (error) {
        ElMessage.error('上传失败')
      }
    }
    
    // 用于带搜索条件的分页查询
    const getTrainsWithSearch = async () => {
      loading.value = true
      try {
        const response = await api.get('/trains/search/advanced', {
          params: {
            code: searchForm.value.code || null,
            capacity: searchForm.value.capacity ? parseFloat(searchForm.value.capacity) : null,
            page: pagination.value.currentPage - 1,
            size: pagination.value.pageSize
          }
        })
        trains.value = response.content || response
        // 假设后端返回了总数，如果没有则使用response.length
        pagination.value.total = response.totalElements || response.length || response.content?.length || response.length
      } catch (error) {
        ElMessage.error('获取列车列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 检查是否有搜索条件
    const hasSearchCondition = () => {
      return (searchForm.value.code && searchForm.value.code.trim() !== '') ||
             (searchForm.value.capacity && searchForm.value.capacity.trim() !== '')
    }
    
    // 分页处理
    const handleSizeChange = (size) => {
      pagination.value.pageSize = size
      // 如果当前有搜索条件，则使用带搜索条件的查询，否则使用普通查询
      if (hasSearchCondition()) {
        getTrainsWithSearch()
      } else {
        getTrains()
      }
    }
    
    const handleCurrentChange = (page) => {
      pagination.value.currentPage = page
      // 如果当前有搜索条件，则使用带搜索条件的查询，否则使用普通查询
      if (hasSearchCondition()) {
        getTrainsWithSearch()
      } else {
        getTrains()
      }
    }
    
    onMounted(() => {
      // 初始化时只设置分页信息，不加载大量数据
      pagination.value = {
        currentPage: 1,
        pageSize: 10,
        total: 0
      }
      getTrains()
    })
    
    return {
      trains,
      loading,
      searchForm,
      dialogVisible,
      dialogType,
      dialogTitle,
      trainForm,
      trainRules,
      pagination,
      importDialogVisible,
      fileList,
      searchTrains,
      resetSearch,
      openAddDialog,
      editTrain,
      saveTrain,
      deleteTrain,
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
.train-management {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.dialog-footer {
  text-align: right;
}
</style>