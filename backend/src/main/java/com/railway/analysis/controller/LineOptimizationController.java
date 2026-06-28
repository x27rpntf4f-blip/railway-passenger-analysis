package com.railway.analysis.controller;

import com.railway.analysis.service.optimization.LineOptimizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis/line-optimization")
@CrossOrigin(origins = "*")
public class LineOptimizationController {

    @Autowired
    private LineOptimizationService lineOptimizationService;

    // 线路负载分析API
    @GetMapping("/line-load")
    public ResponseEntity<List<Map<String, Object>>> getLineLoadAnalysis(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = lineOptimizationService.getLineLoadAnalysis(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/train-load")
    public ResponseEntity<List<Map<String, Object>>> getTrainLoadAnalysis(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = lineOptimizationService.getTrainLoadAnalysis(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // 线路可视化展示API
    @GetMapping("/line-visualization")
    public ResponseEntity<List<Map<String, Object>>> getLineVisualizationData(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = lineOptimizationService.getLineVisualizationData(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/train-visualization")
    public ResponseEntity<List<Map<String, Object>>> getTrainVisualizationData(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = lineOptimizationService.getTrainVisualizationData(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // 线路优化建议API
    @GetMapping("/suggestions")
    public ResponseEntity<List<Map<String, Object>>> getLineOptimizationSuggestions(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = lineOptimizationService.getLineOptimizationSuggestions(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/schedule-optimization")
    public ResponseEntity<List<Map<String, Object>>> getTrainScheduleOptimization(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = lineOptimizationService.getTrainScheduleOptimization(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // 枢纽识别API
    @GetMapping("/hub-stations")
    public ResponseEntity<List<Map<String, Object>>> getHubStations(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = lineOptimizationService.getHubStations(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/critical-lines")
    public ResponseEntity<List<Map<String, Object>>> getCriticalLines(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = lineOptimizationService.getCriticalLines(startDate, endDate);
        return ResponseEntity.ok(result);
    }
}