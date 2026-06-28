import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'
import Dashboard from './components/Dashboard.vue'
import StationManagement from './components/StationManagement.vue'
import TrainManagement from './components/TrainManagement.vue'
import LineStationManagement from './components/LineStationManagement.vue'
import TicketSaleManagement from './components/TicketSaleManagement.vue'
import PassengerFlowAnalysis from './components/PassengerFlowAnalysis.vue'
import LineOptimization from './components/LineOptimization.vue'
import StationEvaluation from './components/StationEvaluation.vue'
import DataImport from './components/DataImport.vue'

const routes = [
  { path: '/', component: Dashboard },
  { path: '/dashboard', component: Dashboard },
  { path: '/stations', component: StationManagement },
  { path: '/trains', component: TrainManagement },
  { path: '/line-stations', component: LineStationManagement },
  { path: '/ticket-sales', component: TicketSaleManagement },
  { path: '/passenger-flow', component: PassengerFlowAnalysis },
  { path: '/line-optimization', component: LineOptimization },
  { path: '/station-evaluation', component: StationEvaluation },
  { path: '/data-import', component: DataImport }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const app = createApp(App)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(router)
app.use(ElementPlus)
app.mount('#app')