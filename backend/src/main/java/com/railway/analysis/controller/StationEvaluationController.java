package com.railway.analysis.controller;

import com.railway.analysis.service.evaluation.StationEvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis/station-evaluation")
@CrossOrigin(origins = "*")
public class StationEvaluationController {

    @Autowired
    private StationEvaluationService stationEvaluationService;

    // 站点繁忙度评估API
    @GetMapping("/busyness-ranking")
    public ResponseEntity<List<Map<String, Object>>> getStationBusynessRanking(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = stationEvaluationService.getStationBusynessRanking(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/busyness-details/{stationId}")
    public ResponseEntity<Map<String, Object>> getStationBusynessDetails(
            @PathVariable Long stationId,
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        Map<String, Object> result = stationEvaluationService.getStationBusynessDetails(stationId, startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // 站点功能角色分析API
    @GetMapping("/role-analysis")
    public ResponseEntity<List<Map<String, Object>>> getStationRoleAnalysis(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = stationEvaluationService.getStationRoleAnalysis(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/transfer-efficiency")
    public ResponseEntity<List<Map<String, Object>>> getStationTransferEfficiency(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = stationEvaluationService.getStationTransferEfficiency(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // 服务能力评估API
    @GetMapping("/service-capacity")
    public ResponseEntity<List<Map<String, Object>>> getStationServiceCapacityEvaluation(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = stationEvaluationService.getStationServiceCapacityEvaluation(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/service-capacity-details/{stationId}")
    public ResponseEntity<Map<String, Object>> getStationServiceCapacityDetails(@PathVariable Long stationId) {
        Map<String, Object> result = stationEvaluationService.getStationServiceCapacityDetails(stationId);
        return ResponseEntity.ok(result);
    }

    // 站点综合评估API
    @GetMapping("/comprehensive-evaluation")
    public ResponseEntity<List<Map<String, Object>>> getStationComprehensiveEvaluation(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = stationEvaluationService.getStationComprehensiveEvaluation(startDate, endDate);
        return ResponseEntity.ok(result);
    }
}