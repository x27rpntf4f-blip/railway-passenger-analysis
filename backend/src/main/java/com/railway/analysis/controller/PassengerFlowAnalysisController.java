package com.railway.analysis.controller;

import com.railway.analysis.service.analysis.PassengerFlowAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis/passenger-flow")
@CrossOrigin(origins = "*")
public class PassengerFlowAnalysisController {

    @Autowired
    private PassengerFlowAnalysisService passengerFlowAnalysisService;

    // 基础统计分析API
    @GetMapping("/daily")
    public ResponseEntity<Map<String, Object>> getDailyPassengerFlow(@RequestParam String date) {
        Map<String, Object> result = passengerFlowAnalysisService.getDailyPassengerFlow(date);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/weekly")
    public ResponseEntity<Map<String, Object>> getWeeklyPassengerFlow(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        Map<String, Object> result = passengerFlowAnalysisService.getWeeklyPassengerFlow(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/monthly")
    public ResponseEntity<Map<String, Object>> getMonthlyPassengerFlow(@RequestParam String month) {
        Map<String, Object> result = passengerFlowAnalysisService.getMonthlyPassengerFlow(month);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/yearly")
    public ResponseEntity<Map<String, Object>> getYearlyPassengerFlow(@RequestParam String year) {
        Map<String, Object> result = passengerFlowAnalysisService.getYearlyPassengerFlow(year);
        return ResponseEntity.ok(result);
    }

    // 客流量同比增长率API
    @GetMapping("/growth-rate")
    public ResponseEntity<Double> getYearOverYearGrowthRate(
            @RequestParam String currentYear, 
            @RequestParam String previousYear) {
        Double growthRate = passengerFlowAnalysisService.getYearOverYearGrowthRate(currentYear, previousYear);
        return ResponseEntity.ok(growthRate);
    }

    // 站点客流量统计API
    @GetMapping("/stations/volume")
    public ResponseEntity<List<Map<String, Object>>> getStationPassengerVolumeByDateRange(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = passengerFlowAnalysisService.getStationPassengerVolumeByDateRange(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/stations/top")
    public ResponseEntity<List<Map<String, Object>>> getTopStationsByPassengerVolume(
            @RequestParam String startDate, 
            @RequestParam String endDate, 
            @RequestParam(defaultValue = "10") int topN) {
        List<Map<String, Object>> result = passengerFlowAnalysisService.getTopStationsByPassengerVolume(startDate, endDate, topN);
        return ResponseEntity.ok(result);
    }

    // 线路客流量统计API
    @GetMapping("/lines/volume")
    public ResponseEntity<List<Map<String, Object>>> getLinePassengerVolumeByDateRange(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = passengerFlowAnalysisService.getLinePassengerVolumeByDateRange(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/lines/top")
    public ResponseEntity<List<Map<String, Object>>> getTopLinesByPassengerVolume(
            @RequestParam String startDate, 
            @RequestParam String endDate, 
            @RequestParam(defaultValue = "10") int topN) {
        List<Map<String, Object>> result = passengerFlowAnalysisService.getTopLinesByPassengerVolume(startDate, endDate, topN);
        return ResponseEntity.ok(result);
    }

    // 列车客流量统计API
    @GetMapping("/trains/volume")
    public ResponseEntity<List<Map<String, Object>>> getTrainPassengerVolumeByDateRange(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = passengerFlowAnalysisService.getTrainPassengerVolumeByDateRange(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/trains/top")
    public ResponseEntity<List<Map<String, Object>>> getTopTrainsByPassengerVolume(
            @RequestParam String startDate, 
            @RequestParam String endDate, 
            @RequestParam(defaultValue = "10") int topN) {
        List<Map<String, Object>> result = passengerFlowAnalysisService.getTopTrainsByPassengerVolume(startDate, endDate, topN);
        return ResponseEntity.ok(result);
    }

    // 时空分布分析API
    @GetMapping("/distribution/hourly")
    public ResponseEntity<Map<String, Object>> getHourlyPassengerDistribution(@RequestParam String date) {
        Map<String, Object> result = passengerFlowAnalysisService.getHourlyPassengerDistribution(date);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/distribution/weekly")
    public ResponseEntity<Map<String, Object>> getWeeklyPassengerDistribution(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        Map<String, Object> result = passengerFlowAnalysisService.getWeeklyPassengerDistribution(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/od-flow")
    public ResponseEntity<List<Map<String, Object>>> getODPassengerFlow(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<Map<String, Object>> result = passengerFlowAnalysisService.getODPassengerFlow(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // 客流预测API
    @GetMapping("/prediction")
    public ResponseEntity<List<Map<String, Object>>> predictPassengerFlow(
            @RequestParam String startDate, 
            @RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> result = passengerFlowAnalysisService.predictPassengerFlow(startDate, days);
        return ResponseEntity.ok(result);
    }
    
    // 旅客出行行为特征分析API
    @GetMapping("/behavior-analysis")
    public ResponseEntity<Map<String, Object>> analyzePassengerBehavior(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        Map<String, Object> result = passengerFlowAnalysisService.analyzePassengerBehavior(startDate, endDate);
        return ResponseEntity.ok(result);
    }
    
    // 客流规律识别API
    @GetMapping("/flow-patterns")
    public ResponseEntity<Map<String, Object>> identifyPassengerFlowPatterns(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        Map<String, Object> result = passengerFlowAnalysisService.identifyPassengerFlowPatterns(startDate, endDate);
        return ResponseEntity.ok(result);
    }
    
    // 运营决策支持数据API
    @GetMapping("/operational-data")
    public ResponseEntity<Map<String, Object>> getOperationalDecisionSupportData(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        Map<String, Object> result = passengerFlowAnalysisService.getOperationalDecisionSupportData(startDate, endDate);
        return ResponseEntity.ok(result);
    }
    
    // 时间分布分析API
    @GetMapping("/time-distribution")
    public ResponseEntity<Map<String, Object>> getTimeDistributionAnalysis(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        Map<String, Object> result = passengerFlowAnalysisService.getTimeDistributionAnalysis(startDate, endDate);
        return ResponseEntity.ok(result);
    }
    
    // 空间分布分析API
    @GetMapping("/space-distribution")
    public ResponseEntity<Map<String, Object>> getSpaceDistributionAnalysis(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        Map<String, Object> result = passengerFlowAnalysisService.getSpaceDistributionAnalysis(startDate, endDate);
        return ResponseEntity.ok(result);
    }
}