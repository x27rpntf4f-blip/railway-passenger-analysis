package com.railway.analysis.controller;

import com.railway.analysis.service.DataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/data")
@CrossOrigin(origins = "*")
public class DataController {

    @Autowired
    private DataService dataService;

    // 上传并导入站点数据
    @PostMapping("/stations/import")
    public ResponseEntity<Map<String, Object>> importStations(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        try {
            dataService.importStationsFromExcel(file);
            response.put("success", true);
            response.put("message", "站点数据导入成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "站点数据导入失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    // 上传并导入列车数据
    @PostMapping("/trains/import")
    public ResponseEntity<Map<String, Object>> importTrains(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        try {
            dataService.importTrainsFromExcel(file);
            response.put("success", true);
            response.put("message", "列车数据导入成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "列车数据导入失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    // 上传并导入线路站点数据
    @PostMapping("/line-stations/import")
    public ResponseEntity<Map<String, Object>> importLineStations(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        try {
            dataService.importLineStationsFromExcel(file);
            response.put("success", true);
            response.put("message", "线路站点数据导入成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "线路站点数据导入失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    // 上传并导入票务销售数据
    @PostMapping("/ticket-sales/import")
    public ResponseEntity<Map<String, Object>> importTicketSales(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        try {
            dataService.importTicketSalesFromExcel(file);
            response.put("success", true);
            response.put("message", "票务销售数据导入成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "票务销售数据导入失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    // 获取线路信息
    @GetMapping("/lines")
    public ResponseEntity<List<Map<String, Object>>> getLines(
            @RequestParam(required = false) String date) {
        List<Map<String, Object>> lines = new java.util.ArrayList<>();
        
        try {
            if (date != null && !date.isEmpty()) {
                // 如果提供了日期参数，返回该日期下有记录的线路
                lines = dataService.getLinesByDate(date);
            } else {
                // 否则返回所有线路
                lines = dataService.getAllLines();
            }
        } catch (Exception e) {
            System.out.println("获取线路数据失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return ResponseEntity.ok(lines);
    }
}