<template>
  <div id="app">
    <el-container>
      <el-aside width="200px" style="background-color: #545c64;">
        <el-menu
          :default-active="activeMenu"
          class="el-menu-vertical-demo"
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#ffd04b"
          router
        >
          <div class="logo" style="color: white; text-align: center; padding: 20px 0; font-size: 18px; font-weight: bold;">
            铁路分析系统
          </div>
          <el-menu-item index="/dashboard">
            <el-icon><House /></el-icon>
            <span>数据总览</span>
          </el-menu-item>
          <el-sub-menu index="data-management">
            <template #title>
              <el-icon><DataAnalysis /></el-icon>
              <span>数据管理</span>
            </template>
            <el-menu-item index="/stations">站点管理</el-menu-item>
            <el-menu-item index="/trains">列车管理</el-menu-item>
            <el-menu-item index="/line-stations">线路站点</el-menu-item>
            <el-menu-item index="/ticket-sales">票务管理</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="analysis">
            <template #title>
              <el-icon><Histogram /></el-icon>
              <span>数据分析</span>
            </template>
            <el-menu-item index="/passenger-flow">客流分析</el-menu-item>
            <el-menu-item index="/line-optimization">线路优化</el-menu-item>
            <el-menu-item index="/station-evaluation">站点评估</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>
      
      <el-container>
        <el-header style="background-color: #409EFF; color: white; display: flex; align-items: center;">
          <h2 style="margin: 0;">成渝地区铁路客运智能分析与可视化系统</h2>
        </el-header>
        
        <el-main>
          <router-view />
        </el-main>
        
        <el-footer style="background-color: #f2f6fc; text-align: center; padding: 10px;">
          © 2025 成渝地区铁路客运智能分析与可视化系统
        </el-footer>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { 
  House, 
  DataAnalysis, 
  Histogram,
  Upload
} from '@element-plus/icons-vue'

export default {
  name: 'App',
  components: {
    House,
    DataAnalysis,
    Histogram,
    Upload
  },
  setup() {
    const route = useRoute()
    const activeMenu = ref('/dashboard')
    
    watch(
      () => route.path,
      (newPath) => {
        activeMenu.value = newPath
      },
      { immediate: true }
    )
    
    return {
      activeMenu
    }
  }
}
</script>

<style>
#app {
  height: 100vh;
}

.el-header {
  background-color: #409EFF;
  color: #333;
  line-height: 60px;
}

.el-aside {
  color: #333;
}
</style>