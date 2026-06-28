package com.railway.analysis.service.evaluation;

import java.util.List;
import java.util.Map;

public interface StationEvaluationService {
    // 站点繁忙度评估
    List<Map<String, Object>> getStationBusynessRanking(String startDate, String endDate);
    Map<String, Object> getStationBusynessDetails(Long stationId, String startDate, String endDate);
    
    // 站点功能角色分析
    List<Map<String, Object>> getStationRoleAnalysis(String startDate, String endDate);
    List<Map<String, Object>> getStationTransferEfficiency(String startDate, String endDate);
    
    // 服务能力评估
    List<Map<String, Object>> getStationServiceCapacityEvaluation(String startDate, String endDate);
    Map<String, Object> getStationServiceCapacityDetails(Long stationId);
    
    // 站点综合评估
    List<Map<String, Object>> getStationComprehensiveEvaluation(String startDate, String endDate);
}