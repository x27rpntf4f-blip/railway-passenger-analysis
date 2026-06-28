package com.railway.analysis.service.optimization;

import java.util.List;
import java.util.Map;

public interface LineOptimizationService {
    // 线路负载分析
    List<Map<String, Object>> getLineLoadAnalysis(String startDate, String endDate);
    List<Map<String, Object>> getTrainLoadAnalysis(String startDate, String endDate);
    
    // 线路可视化展示
    List<Map<String, Object>> getLineVisualizationData(String startDate, String endDate);
    List<Map<String, Object>> getTrainVisualizationData(String startDate, String endDate);
    
    // 线路优化建议
    List<Map<String, Object>> getLineOptimizationSuggestions(String startDate, String endDate);
    List<Map<String, Object>> getTrainScheduleOptimization(String startDate, String endDate);
    
    // 枢纽识别
    List<Map<String, Object>> getHubStations(String startDate, String endDate);
    List<Map<String, Object>> getCriticalLines(String startDate, String endDate);
}