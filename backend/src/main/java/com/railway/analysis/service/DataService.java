package com.railway.analysis.service;

import com.railway.analysis.entity.Station;
import com.railway.analysis.entity.Train;
import com.railway.analysis.entity.LineStation;
import com.railway.analysis.entity.TicketSale;
import com.railway.analysis.entity.LineStationWithPassenger;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DataService {
    // 站点管理
    List<Station> getAllStations();
    Page<Station> getAllStations(Pageable pageable);
    Station getStationById(Long id);
    Station saveStation(Station station);
    void deleteStation(Long id);
    List<Station> getStationsByIds(List<Long> ids);
    List<Station> searchStations(String name);
    List<Station> searchStationsAdvanced(String name, String code, String telecode);
    Page<Station> searchStationsAdvancedWithPagination(String name, String code, String telecode, Pageable pageable);

    // 列车管理
    List<Train> getAllTrains();
    Page<Train> getAllTrains(Pageable pageable);
    Train getTrainById(Long id);
    Train saveTrain(Train train);
    void deleteTrain(Long id);
    List<Train> searchTrains(String code);
    List<Train> searchTrainsAdvanced(String code, Double capacity);
    Page<Train> searchTrainsAdvancedWithPagination(String code, Double capacity, Pageable pageable);

    // 线路站点管理
    List<LineStation> getAllLineStations();
    Page<LineStation> getAllLineStations(Pageable pageable);
    LineStation getLineStationById(Long id);
    LineStation saveLineStation(LineStation lineStation);
    void deleteLineStation(Long id);
    List<LineStation> getLineStationsByLineId(Long lineId);
    List<LineStationWithPassenger> getLineStationsByLineIdAndDate(Long lineId, String date);
    List<LineStation> searchLineStationsAdvanced(Long lineId, Long stationId, Double distance, Integer stopFlag);
    Page<LineStation> searchLineStationsAdvancedWithPagination(Long lineId, Long stationId, Double distance, Integer stopFlag, Pageable pageable);

    // 票务销售管理
    List<TicketSale> getAllTicketSales();
    Page<TicketSale> getAllTicketSales(Pageable pageable);
    TicketSale getTicketSaleById(Long id);
    TicketSale saveTicketSale(TicketSale ticketSale);
    void deleteTicketSale(Long id);
    List<TicketSale> getTicketSalesByDateRange(String startDate, String endDate);
    List<TicketSale> searchTicketSalesAdvanced(Long stationId, Long trainId, String operationDate, Long lineId, Double boardingCount, Double revenue);
    Page<TicketSale> searchTicketSalesAdvancedWithPagination(Long stationId, Long trainId, String operationDate, Long lineId, Double boardingCount, Double revenue, Pageable pageable);
    List<TicketSale> findByStationId(Long stationId);
    List<TicketSale> findByStationIdWithPagination(Long stationId, int page, int size);
    List<TicketSale> findByTrainIdWithPagination(Long trainId, int page, int size);
    List<TicketSale> findByLineIdWithPagination(Long lineId, int page, int size);

    // 数据导入功能
    void importStationsFromExcel(MultipartFile file);
    void importTrainsFromExcel(MultipartFile file);
    void importLineStationsFromExcel(MultipartFile file);
    void importTicketSalesFromExcel(MultipartFile file);
    
    // 统计数据
    long getStationCount();
    long getTrainCount();
    long getLineStationCount();
    long getTicketSaleCount();
    
    // 线路数据
    List<Long> getUniqueLineIds();
    List<Map<String, Object>> getAllLines();
    List<Map<String, Object>> getLinesByDate(String date);
    
    // 按线路统计
    long getLineStationCountByLineId(Long lineId);
    
    // 地理编码服务
    java.util.Map<String, Object> geocodeStation(String stationName);
    void updateStationCoordinates();
    
    // 站点坐标统计
    java.util.Map<String, Object> getStationCoordinateStats();
    
    // 客流数据计算
    void calculateAndSetStationPassengerVolume();
}