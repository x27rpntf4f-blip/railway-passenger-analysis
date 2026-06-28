package com.railway.analysis.service.evaluation.impl;

import com.railway.analysis.entity.Station;
import com.railway.analysis.repository.StationRepository;
import com.railway.analysis.repository.TicketSaleRepository;
import com.railway.analysis.service.evaluation.StationEvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StationEvaluationServiceImpl implements StationEvaluationService {

    @Autowired
    private TicketSaleRepository ticketSaleRepository;
    
    @Autowired
    private StationRepository stationRepository;

    @Override
    public List<Map<String, Object>> getStationBusynessRanking(String startDate, String endDate) {
        List<Object[]> results = ticketSaleRepository.findStationTrafficByDateRange(startDate, endDate);
        results.sort((a, b) -> ((Long) b[1]).compareTo((Long) a[1])); // 按客流量降序排列
        
        List<Map<String, Object>> ranking = new ArrayList<>();
        
        // 提取所有站点ID用于批量查询
        List<Long> stationIds = new ArrayList<>();
        for (Object[] result : results) {
            stationIds.add(((Number) result[0]).longValue());
        }
        
        // 批量查询站点信息
        List<Station> stations = stationRepository.findByIds(stationIds);
        Map<Long, Station> stationMap = new HashMap<>();
        for (Station station : stations) {
            stationMap.put(station.getStationId(), station);
        }
        
        for (int i = 0; i < results.size(); i++) {
            Object[] result = results.get(i);
            Long stationId = ((Number) result[0]).longValue();
            Long passengerCount = ((Number) result[1]).longValue();
            
            Map<String, Object> item = new HashMap<>();
            item.put("stationId", stationId);
            item.put("stationName", stationMap.get(stationId) != null ? stationMap.get(stationId).getStationName() : "未知站点");
            item.put("passengerCount", passengerCount);
            item.put("rank", i + 1);
            item.put("busynessIndex", calculateBusynessIndex(passengerCount));
            item.put("busynessLevel", getBusynessLevel(passengerCount));
            ranking.add(item);
        }
        
        return ranking;
    }

    @Override
    public Map<String, Object> getStationBusynessDetails(Long stationId, String startDate, String endDate) {
        List<Object[]> results = ticketSaleRepository.findStationTrafficByDateRange(startDate, endDate)
            .stream()
            .filter(result -> ((Number) result[0]).longValue() == stationId)
            .toList();
        
        Map<String, Object> details = new HashMap<>();
        if (!results.isEmpty()) {
            Object[] result = results.get(0);
            Long passengerCount = ((Number) result[1]).longValue();
            
            // 获取站点信息
            Station station = stationRepository.findById(stationId).orElse(null);
            
            details.put("stationId", stationId);
            details.put("stationName", station != null ? station.getStationName() : "未知站点");
            details.put("passengerCount", passengerCount);
            details.put("busynessIndex", calculateBusynessIndex(passengerCount));
            details.put("busynessLevel", getBusynessLevel(passengerCount));
        }
        
        return details;
    }

    @Override
    public List<Map<String, Object>> getStationRoleAnalysis(String startDate, String endDate) {
        List<Object[]> results = ticketSaleRepository.findStationTrafficByDateRange(startDate, endDate);
        List<Map<String, Object>> roles = new ArrayList<>();
        
        // 提取所有站点ID用于批量查询
        List<Long> stationIds = new ArrayList<>();
        for (Object[] result : results) {
            stationIds.add(((Number) result[0]).longValue());
        }
        
        // 批量查询站点信息
        List<Station> stations = stationRepository.findByIds(stationIds);
        Map<Long, Station> stationMap = new HashMap<>();
        for (Station station : stations) {
            stationMap.put(station.getStationId(), station);
        }
        
        // 提取所有客流量数据用于相对排名
        List<Long> allPassengerCounts = new ArrayList<>();
        for (Object[] result : results) {
            allPassengerCounts.add(((Number) result[1]).longValue());
        }
        
        // 获取更详细的站点角色分析数据
        List<Object[]> detailedResults = ticketSaleRepository.findDetailedStationTrafficByDateRange(startDate, endDate);
        Map<Long, Map<String, Long>> stationRoleDetails = new HashMap<>();
        
        for (Object[] result : detailedResults) {
            Long stationId = ((Number) result[0]).longValue();
            String stationType = (String) result[1]; // 'origin', 'destination', 'boarding', 'arrival', 'final_destination'
            Long count = ((Number) result[2]).longValue();
            
            stationRoleDetails.putIfAbsent(stationId, new HashMap<>());
            stationRoleDetails.get(stationId).put(stationType, count);
        }
        
        for (Object[] result : results) {
            Long stationId = ((Number) result[0]).longValue();
            Long passengerCount = ((Number) result[1]).longValue();
            
            Map<String, Object> role = new HashMap<>();
            role.put("stationId", stationId);
            role.put("stationName", stationMap.get(stationId) != null ? stationMap.get(stationId).getStationName() : "未知站点");
            role.put("passengerCount", passengerCount);
            
            // 获取站点详细角色信息
            Map<String, Long> roleDetails = stationRoleDetails.getOrDefault(stationId, new HashMap<>());
            
            // 使用更详细的站点角色分析方法
            role.put("role", determineStationRoleWithDetails(passengerCount, allPassengerCounts, roleDetails));
            roles.add(role);
        }
        
        return roles;
    }

    @Override
    public List<Map<String, Object>> getStationTransferEfficiency(String startDate, String endDate) {
        // 简化实现：基于客流量评估换乘效率
        List<Object[]> results = ticketSaleRepository.findStationTrafficByDateRange(startDate, endDate);
        List<Map<String, Object>> efficiency = new ArrayList<>();
        
        // 提取所有站点ID用于批量查询
        List<Long> stationIds = new ArrayList<>();
        for (Object[] result : results) {
            stationIds.add(((Number) result[0]).longValue());
        }
        
        // 批量查询站点信息
        List<Station> stations = stationRepository.findByIds(stationIds);
        Map<Long, Station> stationMap = new HashMap<>();
        for (Station station : stations) {
            stationMap.put(station.getStationId(), station);
        }
        
        for (Object[] result : results) {
            Long stationId = ((Number) result[0]).longValue();
            Long passengerCount = ((Number) result[1]).longValue();
            
            Map<String, Object> item = new HashMap<>();
            item.put("stationId", stationId);
            item.put("stationName", stationMap.get(stationId) != null ? stationMap.get(stationId).getStationName() : "未知站点");
            item.put("passengerCount", passengerCount);
            item.put("transferEfficiency", calculateTransferEfficiency(passengerCount));
            efficiency.add(item);
        }
        
        return efficiency;
    }

    @Override
    public List<Map<String, Object>> getStationServiceCapacityEvaluation(String startDate, String endDate) {
        List<Object[]> results = ticketSaleRepository.findStationTrafficByDateRange(startDate, endDate);
        List<Map<String, Object>> evaluation = new ArrayList<>();
        
        // 提取所有站点ID用于批量查询
        List<Long> stationIds = new ArrayList<>();
        for (Object[] result : results) {
            stationIds.add(((Number) result[0]).longValue());
        }
        
        // 批量查询站点信息
        List<Station> stations = stationRepository.findByIds(stationIds);
        Map<Long, Station> stationMap = new HashMap<>();
        for (Station station : stations) {
            stationMap.put(station.getStationId(), station);
        }
        
        for (Object[] result : results) {
            Long stationId = ((Number) result[0]).longValue();
            Long passengerCount = ((Number) result[1]).longValue();
            
            Map<String, Object> item = new HashMap<>();
            item.put("stationId", stationId);
            item.put("stationName", stationMap.get(stationId) != null ? stationMap.get(stationId).getStationName() : "未知站点");
            item.put("passengerCount", passengerCount);
            item.put("capacityUtilization", calculateCapacityUtilization(passengerCount));
            item.put("serviceLevel", getServiceLevel(passengerCount));
            evaluation.add(item);
        }
        
        return evaluation;
    }

    @Override
    public Map<String, Object> getStationServiceCapacityDetails(Long stationId) {
        // 简化实现：返回站点服务能力详情
        Map<String, Object> details = new HashMap<>();
        details.put("stationId", stationId);
        
        // 获取站点信息
        Station station = stationRepository.findById(stationId).orElse(null);
        details.put("stationName", station != null ? station.getStationName() : "未知站点");
        
        details.put("platformCount", 10); // 假设平台数量
        details.put("estimatedCapacity", 50000); // 假设日容量
        details.put("currentLoad", 35000); // 假设当前负载
        details.put("utilizationRate", 0.7); // 假设利用率
        return details;
    }

    @Override
    public List<Map<String, Object>> getStationComprehensiveEvaluation(String startDate, String endDate) {
        List<Object[]> results = ticketSaleRepository.findStationTrafficByDateRange(startDate, endDate);
        List<Map<String, Object>> evaluation = new ArrayList<>();
        
        // 提取所有站点ID用于批量查询
        List<Long> stationIds = new ArrayList<>();
        for (Object[] result : results) {
            stationIds.add(((Number) result[0]).longValue());
        }
        
        // 批量查询站点信息
        List<Station> stations = stationRepository.findByIds(stationIds);
        Map<Long, Station> stationMap = new HashMap<>();
        for (Station station : stations) {
            stationMap.put(station.getStationId(), station);
        }
        
        // 获取更详细的站点角色分析数据
        List<Object[]> detailedResults = ticketSaleRepository.findDetailedStationTrafficByDateRange(startDate, endDate);
        Map<Long, Map<String, Long>> stationRoleDetails = new HashMap<>();
        
        for (Object[] result : detailedResults) {
            Long stationId = ((Number) result[0]).longValue();
            String stationType = (String) result[1]; // 'origin', 'destination', 'boarding', 'arrival', 'final_destination'
            Long count = ((Number) result[2]).longValue();
            
            stationRoleDetails.putIfAbsent(stationId, new HashMap<>());
            stationRoleDetails.get(stationId).put(stationType, count);
        }
        
        // 提取所有客流量数据用于相对排名
        List<Long> allPassengerCounts = new ArrayList<>();
        for (Object[] result : results) {
            allPassengerCounts.add(((Number) result[1]).longValue());
        }
        
        // 先收集所有数据
        for (Object[] result : results) {
            Long stationId = ((Number) result[0]).longValue();
            Long passengerCount = ((Number) result[1]).longValue();
            
            Map<String, Object> item = new HashMap<>();
            item.put("stationId", stationId);
            item.put("stationName", stationMap.get(stationId) != null ? stationMap.get(stationId).getStationName() : "未知站点");
            item.put("passengerCount", passengerCount);
            item.put("busynessIndex", calculateBusynessIndex(passengerCount));
            item.put("serviceLevel", getServiceLevel(passengerCount));
            item.put("comprehensiveScore", calculateComprehensiveScore(passengerCount));
            
            // 获取站点详细角色信息
            Map<String, Long> roleDetails = stationRoleDetails.getOrDefault(stationId, new HashMap<>());
            
            // 使用更详细的站点角色分析方法
            String role = determineStationRoleWithDetails(passengerCount, allPassengerCounts, roleDetails);
            item.put("role", role);
            
            evaluation.add(item);
        }
        
        // 按综合评分排序
        evaluation.sort((a, b) -> ((Double) b.get("comprehensiveScore")).compareTo((Double) a.get("comprehensiveScore")));
        
        // 添加排名
        for (int i = 0; i < evaluation.size(); i++) {
            evaluation.get(i).put("rank", i + 1);
        }
        
        return evaluation;
    }
    
    // 辅助方法
    private double calculateBusynessIndex(Long passengerCount) {
        // 简化计算繁忙指数
        return Math.min(1.0, passengerCount / 50000.0);
    }
    
    private String getBusynessLevel(Long passengerCount) {
        double index = calculateBusynessIndex(passengerCount);
        if (index > 0.8) return "非常繁忙";
        if (index > 0.6) return "繁忙";
        if (index > 0.4) return "一般";
        return "不繁忙";
    }
    
    // 为了解决站点角色分配不均的问题，我们使用相对排名方法
    private String determineStationRole(Long passengerCount, List<Long> allPassengerCounts) {
        // 基于相对排名来分配站点角色，而不是固定阈值
        // 将站点按客流量排序，前30%为始发终到站，接下来的40%为中转站，其余为通过站
        
        // 创建排序后的副本
        List<Long> sortedCounts = new ArrayList<>(allPassengerCounts);
        Collections.sort(sortedCounts, Collections.reverseOrder());
        
        int totalStations = sortedCounts.size();
        if (totalStations == 0) return "通过站";
        
        int index = sortedCounts.indexOf(passengerCount);
        if (index == -1) {
            // 如果找不到精确匹配，找到最接近的索引
            for (int i = 0; i < sortedCounts.size(); i++) {
                if (sortedCounts.get(i).equals(passengerCount)) {
                    index = i;
                    break;
                }
            }
            if (index == -1) {
                // 如果仍然找不到，使用二分查找找到插入位置
                index = Collections.binarySearch(sortedCounts, passengerCount, Collections.reverseOrder());
                if (index < 0) {
                    index = -(index + 1); // 转换为正确的插入位置
                }
            }
        }
        
        double percentile = (double) index / totalStations;
        
        if (percentile < 0.3) return "始发终到站";  // 前30%的站点
        if (percentile < 0.7) return "中转站";      // 接下来40%的站点
        return "通过站";                          // 最后30%的站点
    }
    
    // 使用详细数据来确定站点角色
    private String determineStationRoleWithDetails(Long passengerCount, List<Long> allPassengerCounts, Map<String, Long> roleDetails) {
        // 从详细数据中获取各类型票数
        Long originCount = roleDetails.getOrDefault("origin", 0L);      // 起点站票数
        Long destCount = roleDetails.getOrDefault("destination", 0L);   // 终点站票数
        Long boardingCount = roleDetails.getOrDefault("boarding", 0L);  // 售票站票数
        Long arrivalCount = roleDetails.getOrDefault("arrival", 0L);    // 到达站票数
        Long finalDestCount = roleDetails.getOrDefault("final_destination", 0L); // 最远到达站票数
        
        // 始发终到站：起点站或终点站票数多
        boolean isMajorOriginOrDest = (originCount + destCount) > (passengerCount / 2.0);
        
        // 中转站：到达站或最远到达站票数多，但非始发终到
        boolean isMajorTransfer = (arrivalCount + finalDestCount) > (passengerCount / 2.0) && !isMajorOriginOrDest;
        
        // 如果是主要的始发或终到站
        if (isMajorOriginOrDest) {
            return "始发终到站";
        }
        // 如果是主要的中转站
        else if (isMajorTransfer) {
            return "中转站";
        }
        // 否则使用相对排名方法
        else {
            // 使用相对排名方法作为备选
            List<Long> sortedCounts = new ArrayList<>(allPassengerCounts);
            Collections.sort(sortedCounts, Collections.reverseOrder());
            
            int totalStations = sortedCounts.size();
            if (totalStations == 0) return "通过站";
            
            int index = sortedCounts.indexOf(passengerCount);
            if (index == -1) {
                for (int i = 0; i < sortedCounts.size(); i++) {
                    if (sortedCounts.get(i).equals(passengerCount)) {
                        index = i;
                        break;
                    }
                }
                if (index == -1) {
                    index = Collections.binarySearch(sortedCounts, passengerCount, Collections.reverseOrder());
                    if (index < 0) {
                        index = -(index + 1);
                    }
                }
            }
            
            double percentile = (double) index / totalStations;
            
            if (percentile < 0.3) return "始发终到站";
            if (percentile < 0.7) return "中转站";
            return "通过站";
        }
    }
    
    private double calculateTransferEfficiency(Long passengerCount) {
        // 简化计算换乘效率
        return Math.min(1.0, 0.5 + passengerCount / 100000.0);
    }
    
    private double calculateCapacityUtilization(Long passengerCount) {
        // 简化计算容量利用率
        return Math.min(1.0, passengerCount / 40000.0);
    }
    
    private String getServiceLevel(Long passengerCount) {
        double utilization = calculateCapacityUtilization(passengerCount);
        if (utilization > 0.9) return "服务能力不足";
        if (utilization > 0.7) return "服务能力适中";
        return "服务能力充足";
    }
    
    private double calculateComprehensiveScore(Long passengerCount) {
        // 综合评分：繁忙指数0.4 + 服务能力0.3 + 换乘效率0.3
        double busynessIndex = calculateBusynessIndex(passengerCount);
        double capacityUtilization = calculateCapacityUtilization(passengerCount);
        double transferEfficiency = calculateTransferEfficiency(passengerCount);
        
        return busynessIndex * 0.4 + (1 - capacityUtilization) * 0.3 + transferEfficiency * 0.3;
    }
}