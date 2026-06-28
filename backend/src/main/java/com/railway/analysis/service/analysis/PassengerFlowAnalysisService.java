package com.railway.analysis.service.analysis;

import java.util.List;
import java.util.Map;

public interface PassengerFlowAnalysisService {
    // 基础统计分析
    Map<String, Object> getDailyPassengerFlow(String date);
    Map<String, Object> getDailyPassengerFlowForLine(String date, Long lineId);
    Map<String, Object> getWeeklyPassengerFlow(String startDate, String endDate);
    Map<String, Object> getMonthlyPassengerFlow(String month);
    Map<String, Object> getYearlyPassengerFlow(String year);
    
    // 客流量同比增长率
    Double getYearOverYearGrowthRate(String currentYear, String previousYear);
    
    // 站点客流量统计
    List<Map<String, Object>> getStationPassengerVolumeByDateRange(String startDate, String endDate);
    List<Map<String, Object>> getTopStationsByPassengerVolume(String startDate, String endDate, int topN);
    List<Map<String, Object>> getTopStationsByPassengerVolumeForLine(String startDate, String endDate, Long lineId, int topN);
    
    // 线路客流量统计
    List<Map<String, Object>> getLinePassengerVolumeByDateRange(String startDate, String endDate);
    List<Map<String, Object>> getTopLinesByPassengerVolume(String startDate, String endDate, int topN);
    
    // 列车客流量统计
    List<Map<String, Object>> getTrainPassengerVolumeByDateRange(String startDate, String endDate);
    List<Map<String, Object>> getTopTrainsByPassengerVolume(String startDate, String endDate, int topN);
    
    // 时空分布分析
    Map<String, Object> getHourlyPassengerDistribution(String date);
    Map<String, Object> getWeeklyPassengerDistribution(String startDate, String endDate);
    List<Map<String, Object>> getODPassengerFlow(String startDate, String endDate);
    
    // 时空分布分析
    Map<String, Object> getTimeDistributionAnalysis(String startDate, String endDate);
    
    Map<String, Object> getSpaceDistributionAnalysis(String startDate, String endDate);
    
    // 按线路获取小时客流分布
    Map<String, Object> getHourlyPassengerDistributionForLine(String date, Long lineId);
    
    // 客流预测功能（简化版）
    List<Map<String, Object>> predictPassengerFlow(String startDate, int days);
    
    // 旅客出行行为特征分析
    Map<String, Object> analyzePassengerBehavior(String startDate, String endDate);
    
    // 客流规律识别
    Map<String, Object> identifyPassengerFlowPatterns(String startDate, String endDate);
    
    // 运营决策支持数据
    Map<String, Object> getOperationalDecisionSupportData(String startDate, String endDate);
}