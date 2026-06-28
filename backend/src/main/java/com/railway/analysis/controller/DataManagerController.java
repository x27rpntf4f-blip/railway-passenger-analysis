package com.railway.analysis.controller;

import com.railway.analysis.entity.Station;
import com.railway.analysis.entity.Train;
import com.railway.analysis.entity.LineStation;
import com.railway.analysis.entity.TicketSale;
import com.railway.analysis.entity.LineStationWithPassenger;
import com.railway.analysis.service.DataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class DataManagerController {

    @Autowired
    private DataService dataService;

    // 站点管理API
    @GetMapping("/stations")
    public ResponseEntity<Page<Station>> getAllStations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Station> stations = dataService.getAllStations(pageable);
        return ResponseEntity.ok(stations);
    }
    
    @GetMapping("/stations/by-ids")
    public ResponseEntity<List<Station>> getStationsByIds(
            @RequestParam(value = "ids", required = false) String ids) {
        if (ids != null && !ids.isEmpty()) {
            List<Long> stationIds = Arrays.stream(ids.split(","))
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            List<Station> stations = dataService.getStationsByIds(stationIds);
            return ResponseEntity.ok(stations);
        } else {
            Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE);
            List<Station> allStations = dataService.getAllStations(pageable).getContent();
            return ResponseEntity.ok(allStations);
        }
    }
    
    @GetMapping("/stations/{id}")
    public ResponseEntity<Station> getStationById(@PathVariable Long id) {
        Station station = dataService.getStationById(id);
        if (station != null) {
            return ResponseEntity.ok(station);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/stations")
    public ResponseEntity<Station> createStation(@RequestBody Station station) {
        Station savedStation = dataService.saveStation(station);
        return ResponseEntity.ok(savedStation);
    }

    @PutMapping("/stations/{id}")
    public ResponseEntity<Station> updateStation(@PathVariable Long id, @RequestBody Station station) {
        station.setStationId(id);
        Station updatedStation = dataService.saveStation(station);
        return ResponseEntity.ok(updatedStation);
    }

    @DeleteMapping("/stations/{id}")
    public ResponseEntity<Void> deleteStation(@PathVariable Long id) {
        dataService.deleteStation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stations/search")
    public ResponseEntity<List<Station>> searchStations(@RequestParam String name) {
        List<Station> stations = dataService.searchStations(name);
        return ResponseEntity.ok(stations);
    }

    @GetMapping("/stations/search/advanced")
    public ResponseEntity<?> searchStationsAdvanced(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String telecode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (page >= 0 && size > 0) {
            Page<Station> stations = dataService.searchStationsAdvancedWithPagination(name, code, telecode, PageRequest.of(page, size));
            return ResponseEntity.ok(stations);
        } else {
            List<Station> stations = dataService.searchStationsAdvanced(name, code, telecode);
            return ResponseEntity.ok(stations);
        }
    }

    // 列车管理API
    @GetMapping("/trains")
    public ResponseEntity<Page<Train>> getAllTrains(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Train> trains = dataService.getAllTrains(pageable);
        return ResponseEntity.ok(trains);
    }

    @GetMapping("/trains/search")
    public ResponseEntity<List<Train>> searchTrains(@RequestParam String code) {
        List<Train> trains = dataService.searchTrains(code);
        return ResponseEntity.ok(trains);
    }

    @GetMapping("/trains/search/advanced")
    public ResponseEntity<?> searchTrainsAdvanced(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Double capacity,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (page >= 0 && size > 0) {
            Page<Train> trains = dataService.searchTrainsAdvancedWithPagination(code, capacity, PageRequest.of(page, size));
            return ResponseEntity.ok(trains);
        } else {
            List<Train> trains = dataService.searchTrainsAdvanced(code, capacity);
            return ResponseEntity.ok(trains);
        }
    }

    @GetMapping("/trains/{id}")
    public ResponseEntity<Train> getTrainById(@PathVariable Long id) {
        Train train = dataService.getTrainById(id);
        if (train != null) {
            return ResponseEntity.ok(train);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/trains")
    public ResponseEntity<Train> createTrain(@RequestBody Train train) {
        Train savedTrain = dataService.saveTrain(train);
        return ResponseEntity.ok(savedTrain);
    }

    @PutMapping("/trains/{id}")
    public ResponseEntity<Train> updateTrain(@PathVariable Long id, @RequestBody Train train) {
        train.setTrainId(id);
        Train updatedTrain = dataService.saveTrain(train);
        return ResponseEntity.ok(updatedTrain);
    }

    @DeleteMapping("/trains/{id}")
    public ResponseEntity<Void> deleteTrain(@PathVariable Long id) {
        dataService.deleteTrain(id);
        return ResponseEntity.noContent().build();
    }

    // 线路站点管理API
    @GetMapping("/line-stations")
    public ResponseEntity<Page<LineStation>> getAllLineStations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LineStation> lineStations = dataService.getAllLineStations(pageable);
        return ResponseEntity.ok(lineStations);
    }

    @GetMapping("/line-stations/{id}")
    public ResponseEntity<LineStation> getLineStationById(@PathVariable Long id) {
        LineStation lineStation = dataService.getLineStationById(id);
        if (lineStation != null) {
            return ResponseEntity.ok(lineStation);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/line-stations")
    public ResponseEntity<LineStation> createLineStation(@RequestBody LineStation lineStation) {
        LineStation savedLineStation = dataService.saveLineStation(lineStation);
        return ResponseEntity.ok(savedLineStation);
    }

    @PutMapping("/line-stations/{id}")
    public ResponseEntity<LineStation> updateLineStation(@PathVariable Long id, @RequestBody LineStation lineStation) {
        lineStation.setId(id);
        LineStation updatedLineStation = dataService.saveLineStation(lineStation);
        return ResponseEntity.ok(updatedLineStation);
    }

    @DeleteMapping("/line-stations/{id}")
    public ResponseEntity<Void> deleteLineStation(@PathVariable Long id) {
        dataService.deleteLineStation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/line-stations/line/{lineId}")
    public ResponseEntity<List<LineStation>> getLineStationsByLineId(@PathVariable Long lineId) {
        List<LineStation> lineStations = dataService.getLineStationsByLineId(lineId);
        return ResponseEntity.ok(lineStations);
    }
    
    @GetMapping("/line-stations/with-passenger-data")
    public ResponseEntity<List<LineStationWithPassenger>> getLineStationsByLineIdAndDate(
            @RequestParam Long lineId,
            @RequestParam String date) {
        List<LineStationWithPassenger> lineStations = dataService.getLineStationsByLineIdAndDate(lineId, date);
        return ResponseEntity.ok(lineStations);
    }

    @GetMapping("/line-stations/search/advanced")
    public ResponseEntity<?> searchLineStationsAdvanced(
            @RequestParam(required = false) Long lineId,
            @RequestParam(required = false) Long stationId,
            @RequestParam(required = false) Double distance,
            @RequestParam(required = false) Integer stopFlag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (page >= 0 && size > 0) {
            Page<LineStation> lineStations = dataService.searchLineStationsAdvancedWithPagination(lineId, stationId, distance, stopFlag, PageRequest.of(page, size));
            return ResponseEntity.ok(lineStations);
        } else {
            List<LineStation> lineStations = dataService.searchLineStationsAdvanced(lineId, stationId, distance, stopFlag);
            return ResponseEntity.ok(lineStations);
        }
    }

    // 票务销售管理API
    @GetMapping("/ticket-sales")
    public ResponseEntity<Page<TicketSale>> getAllTicketSales(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TicketSale> ticketSales = dataService.getAllTicketSales(pageable);
        return ResponseEntity.ok(ticketSales);
    }

    @GetMapping("/ticket-sales/{id}")
    public ResponseEntity<TicketSale> getTicketSaleById(@PathVariable Long id) {
        TicketSale ticketSale = dataService.getTicketSaleById(id);
        if (ticketSale != null) {
            return ResponseEntity.ok(ticketSale);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/ticket-sales")
    public ResponseEntity<TicketSale> createTicketSale(@RequestBody TicketSale ticketSale) {
        TicketSale savedTicketSale = dataService.saveTicketSale(ticketSale);
        return ResponseEntity.ok(savedTicketSale);
    }

    @PutMapping("/ticket-sales/{id}")
    public ResponseEntity<TicketSale> updateTicketSale(@PathVariable Long id, @RequestBody TicketSale ticketSale) {
        ticketSale.setId(id);
        TicketSale updatedTicketSale = dataService.saveTicketSale(ticketSale);
        return ResponseEntity.ok(updatedTicketSale);
    }

    @DeleteMapping("/ticket-sales/{id}")
    public ResponseEntity<Void> deleteTicketSale(@PathVariable Long id) {
        dataService.deleteTicketSale(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ticket-sales/date-range")
    public ResponseEntity<List<TicketSale>> getTicketSalesByDateRange(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        List<TicketSale> ticketSales = dataService.getTicketSalesByDateRange(startDate, endDate);
        return ResponseEntity.ok(ticketSales);
    }

    @GetMapping("/ticket-sales/search/advanced")
    public ResponseEntity<?> searchTicketSalesAdvanced(
            @RequestParam(required = false) Long stationId,
            @RequestParam(required = false) Long trainId,
            @RequestParam(required = false) String operationDate,
            @RequestParam(required = false) Long lineId,
            @RequestParam(required = false) Double boardingCount,
            @RequestParam(required = false) Double revenue,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // 如果只使用单个参数查询，使用分页优化
        if ((stationId != null && trainId == null && lineId == null) || 
            (trainId != null && stationId == null && lineId == null) || 
            (lineId != null && stationId == null && trainId == null)) {
            
            if (stationId != null) {
                List<TicketSale> ticketSales = dataService.findByStationIdWithPagination(stationId, page, size);
                return ResponseEntity.ok(ticketSales);
            } else if (trainId != null) {
                List<TicketSale> ticketSales = dataService.findByTrainIdWithPagination(trainId, page, size);
                return ResponseEntity.ok(ticketSales);
            } else if (lineId != null) {
                List<TicketSale> ticketSales = dataService.findByLineIdWithPagination(lineId, page, size);
                return ResponseEntity.ok(ticketSales);
            }
        }
        
        // 否则使用原始的高级查询，但也要支持分页
        if (page >= 0 && size > 0) {
            Page<TicketSale> ticketSales = dataService.searchTicketSalesAdvancedWithPagination(stationId, trainId, operationDate, lineId, boardingCount, revenue, PageRequest.of(page, size));
            return ResponseEntity.ok(ticketSales);
        } else {
            List<TicketSale> ticketSales = dataService.searchTicketSalesAdvanced(stationId, trainId, operationDate, lineId, boardingCount, revenue);
            return ResponseEntity.ok(ticketSales);
        }
    }
    
    @GetMapping("/ticket-sales/by-station")
    public ResponseEntity<List<TicketSale>> getTicketSalesByStationId(
            @RequestParam Long stationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<TicketSale> ticketSales = dataService.findByStationIdWithPagination(stationId, page, size);
        return ResponseEntity.ok(ticketSales);
    }
    
    @GetMapping("/ticket-sales/by-train")
    public ResponseEntity<List<TicketSale>> getTicketSalesByTrainId(
            @RequestParam Long trainId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<TicketSale> ticketSales = dataService.findByTrainIdWithPagination(trainId, page, size);
        return ResponseEntity.ok(ticketSales);
    }
    
    @GetMapping("/ticket-sales/by-line")
    public ResponseEntity<List<TicketSale>> getTicketSalesByLineId(
            @RequestParam Long lineId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<TicketSale> ticketSales = dataService.findByLineIdWithPagination(lineId, page, size);
        return ResponseEntity.ok(ticketSales);
    }
    
    // 检查站点坐标状态API
    @GetMapping("/stations/coordinate-stats")
    public ResponseEntity<Map<String, Object>> getStationCoordinateStats() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> stats = dataService.getStationCoordinateStats();
            response.put("success", true);
            response.put("data", stats);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取站点坐标统计失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
    
    // 更新站点坐标API
    @PostMapping("/stations/update-coordinates")
    public ResponseEntity<Map<String, Object>> updateStationCoordinates() {
        Map<String, Object> response = new HashMap<>();
        try {
            dataService.updateStationCoordinates();
            response.put("success", true);
            response.put("message", "站点坐标更新完成");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "站点坐标更新失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
        
    // 计算站点客流数据API
    @PostMapping("/stations/calculate-passenger-volume")
    public ResponseEntity<Map<String, Object>> calculateStationPassengerVolume() {
        Map<String, Object> response = new HashMap<>();
        try {
            dataService.calculateAndSetStationPassengerVolume();
            response.put("success", true);
            response.put("message", "站点客流数据计算完成");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "站点客流数据计算失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
        
    // 线路管理API
    @GetMapping("/manage/lines")
    public ResponseEntity<List<Map<String, Object>>> getAllLines() {
        List<Long> lineIds = dataService.getUniqueLineIds();
        
        // 将线路ID转换为包含名称等信息的格式
        List<Map<String, Object>> lines = new ArrayList<>();
        for (Long lineId : lineIds) {
            Map<String, Object> line = new HashMap<>();
            line.put("id", lineId);
            
            // 根据线路ID生成线路名称
            switch (lineId.intValue()) {
                case 1:
                    line.put("name", "成渝高铁");
                    break;
                case 2:
                    line.put("name", "渝万城际");
                    break;
                case 3:
                    line.put("name", "渝蓉高速");
                    break;
                case 4:
                    line.put("name", "西成高铁");
                    break;
                case 5:
                    line.put("name", "郑渝高铁");
                    break;
                default:
                    line.put("name", "线路" + lineId);
                    break;
            }
            lines.add(line);
        }
        
        return ResponseEntity.ok(lines);
    }
    
    @GetMapping("/ticket-sales/test")
    public ResponseEntity<Map<String, Object>> testTicketSales() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 检查数据库中是否存在票务数据
            long totalTicketSales = dataService.getTicketSaleCount();
            List<TicketSale> allTicketSales = dataService.getAllTicketSales();
            
            response.put("success", true);
            response.put("totalRecords", totalTicketSales);
            
            // 取前5条数据作为样本
            List<TicketSale> sampleData = new ArrayList<>();
            if (allTicketSales != null && !allTicketSales.isEmpty()) {
                int limit = Math.min(5, allTicketSales.size());
                for (int i = 0; i < limit; i++) {
                    sampleData.add(allTicketSales.get(i));
                }
                response.put("sampleData", sampleData);
                
                // 测试按站点ID查询
                Long testStationId = sampleData.get(0).getStationId();
                if (testStationId != null) {
                    List<TicketSale> byStationId = dataService.findByStationId(testStationId);
                    response.put("testStationId", testStationId);
                    response.put("recordsByStationId", byStationId.size());
                }
            } else {
                response.put("sampleData", new ArrayList<>());
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "测试票务数据失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}