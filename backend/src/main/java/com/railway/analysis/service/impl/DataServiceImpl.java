package com.railway.analysis.service.impl;

import com.railway.analysis.entity.Station;
import com.railway.analysis.entity.Train;
import com.railway.analysis.entity.LineStation;
import com.railway.analysis.entity.TicketSale;
import com.railway.analysis.entity.LineStationWithPassenger;
import com.railway.analysis.repository.StationRepository;
import com.railway.analysis.repository.TrainRepository;
import com.railway.analysis.repository.LineRepository;
import com.railway.analysis.repository.LineStationRepository;
import com.railway.analysis.repository.TicketSaleRepository;
import com.railway.analysis.service.DataService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class DataServiceImpl implements DataService {

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private TrainRepository trainRepository;

    @Autowired
    private LineStationRepository lineStationRepository;

    @Autowired
    private TicketSaleRepository ticketSaleRepository;
    
    @Autowired
    private LineRepository lineRepository;
    
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // 高德地图API密钥 - 从配置中获取
    private static final String AMAP_API_KEY = System.getenv("AMAP_API_KEY") != null ? 
        System.getenv("AMAP_API_KEY") : "55a0b6245f6b76f8bbf76d5b397c7846"; // 使用用户提供的新密钥

    // 站点管理实现
    @Override
    public List<Station> getAllStations() {
        return stationRepository.findAll();
    }

    @Override
    public Station getStationById(Long id) {
        return stationRepository.findById(id).orElse(null);
    }
    
    @Override
    public List<Station> getStationsByIds(List<Long> ids) {
        return stationRepository.findByIds(ids);
    }

    @Override
    public Station saveStation(Station station) {
        return stationRepository.save(station);
    }

    @Override
    public void deleteStation(Long id) {
        stationRepository.deleteById(id);
    }

    @Override
    public List<Station> searchStations(String name) {
        return stationRepository.findByStationNameContaining(name);
    }

    @Override
    public List<Station> searchStationsAdvanced(String name, String code, String telecode) {
        return stationRepository.findAdvanced(name, code, telecode);
    }

    @Override
    public Page<Station> searchStationsAdvancedWithPagination(String name, String code, String telecode, Pageable pageable) {
        return stationRepository.findAdvancedWithPagination(name, code, telecode, pageable);
    }

    @Override
    public Page<Train> searchTrainsAdvancedWithPagination(String code, Double capacity, Pageable pageable) {
        return trainRepository.findAdvancedWithPagination(code, capacity, pageable);
    }

    @Override
    public Page<LineStation> searchLineStationsAdvancedWithPagination(Long lineId, Long stationId, Double distance, Integer stopFlag, Pageable pageable) {
        return lineStationRepository.findAdvancedWithPagination(lineId, stationId, distance, stopFlag, pageable);
    }

    @Override
    public Page<Station> getAllStations(Pageable pageable) {
        return stationRepository.findAll(pageable);
    }

    // 列车管理实现
    @Override
    public List<Train> getAllTrains() {
        return trainRepository.findAll();
    }

    @Override
    public Train getTrainById(Long id) {
        return trainRepository.findById(id).orElse(null);
    }

    @Override
    public Train saveTrain(Train train) {
        return trainRepository.save(train);
    }

    @Override
    public void deleteTrain(Long id) {
        trainRepository.deleteById(id);
    }

    @Override
    public List<Train> searchTrains(String code) {
        return trainRepository.findByTrainCodeContaining(code);
    }

    @Override
    public List<Train> searchTrainsAdvanced(String code, Double capacity) {
        return trainRepository.findAdvanced(code, capacity);
    }

    @Override
    public Page<Train> getAllTrains(Pageable pageable) {
        return trainRepository.findAll(pageable);
    }

    // 线路站点管理实现
    @Override
    public List<LineStation> getAllLineStations() {
        return lineStationRepository.findAll();
    }

    @Override
    public LineStation getLineStationById(Long id) {
        return lineStationRepository.findById(id).orElse(null);
    }

    @Override
    public LineStation saveLineStation(LineStation lineStation) {
        return lineStationRepository.save(lineStation);
    }

    @Override
    public void deleteLineStation(Long id) {
        lineStationRepository.deleteById(id);
    }

    @Override
    public List<LineStation> getLineStationsByLineId(Long lineId) {
        return lineStationRepository.findByLineId(lineId);
    }
    
    @Override
    public List<LineStationWithPassenger> getLineStationsByLineIdAndDate(Long lineId, String date) {
        // 获取线路站点信息
        List<LineStation> lineStations = lineStationRepository.findByLineId(lineId);
        
        // 获取该日期和线路的票务销售数据，用于计算客流密度
        List<TicketSale> ticketSales = ticketSaleRepository.findByLineIdAndOperationDate(lineId, date);
        
        // 转换为包含客流数据的列表
        List<LineStationWithPassenger> result = new ArrayList<>();
        
        for (LineStation ls : lineStations) {
            Long stationId = ls.getStationId();
            // 统计该站点的上下客数量
            long passengerCount = ticketSales.stream()
                    .filter(ts -> stationId.equals(ts.getStationId()))
                    .mapToLong(ts -> {
                        double boarding = ts.getBoardingCount() != null ? ts.getBoardingCount() : 0;
                        double alighting = ts.getAlightingCount() != null ? ts.getAlightingCount() : 0;
                        return (long)(boarding + alighting);
                    })
                    .sum();
            
            // 创建包含客流数据的对象
            LineStationWithPassenger lsWithPassenger = new LineStationWithPassenger(
                ls.getId(),
                ls.getLineId(),
                ls.getStationId(),
                ls.getLineStationId(),
                ls.getDistance(),
                ls.getStopFlag(),
                passengerCount
            );
            
            result.add(lsWithPassenger);
        }
        
        return result;
    }

    @Override
    public List<LineStation> searchLineStationsAdvanced(Long lineId, Long stationId, Double distance, Integer stopFlag) {
        return lineStationRepository.findAdvanced(lineId, stationId, distance, stopFlag);
    }

    @Override
    public Page<LineStation> getAllLineStations(Pageable pageable) {
        return lineStationRepository.findAll(pageable);
    }

    // 票务销售管理实现
    @Override
    public List<TicketSale> getAllTicketSales() {
        return ticketSaleRepository.findAll();
    }

    @Override
    public TicketSale getTicketSaleById(Long id) {
        return ticketSaleRepository.findById(id).orElse(null);
    }

    @Override
    public TicketSale saveTicketSale(TicketSale ticketSale) {
        return ticketSaleRepository.save(ticketSale);
    }

    @Override
    public void deleteTicketSale(Long id) {
        ticketSaleRepository.deleteById(id);
    }

    @Override
    public Page<TicketSale> getAllTicketSales(Pageable pageable) {
        return ticketSaleRepository.findAll(pageable);
    }

    @Override
    public List<TicketSale> getTicketSalesByDateRange(String startDate, String endDate) {
        return ticketSaleRepository.findByDateRange(startDate, endDate);
    }

    @Override
    public List<TicketSale> searchTicketSalesAdvanced(Long stationId, Long trainId, String operationDate, Long lineId, Double boardingCount, Double revenue) {
        return ticketSaleRepository.findAdvanced(stationId, trainId, operationDate, lineId, boardingCount, revenue);
    }

    @Override
    public List<TicketSale> findByStationId(Long stationId) {
        return ticketSaleRepository.findByStationId(stationId);
    }

    @Override
    public List<TicketSale> findByStationIdWithPagination(Long stationId, int page, int size) {
        Page<TicketSale> result = ticketSaleRepository.findByStationId(stationId, PageRequest.of(page, size));
        return result.getContent();
    }

    @Override
    public List<TicketSale> findByTrainIdWithPagination(Long trainId, int page, int size) {
        Page<TicketSale> result = ticketSaleRepository.findByTrainId(trainId, PageRequest.of(page, size));
        return result.getContent();
    }

    @Override
    public List<TicketSale> findByLineIdWithPagination(Long lineId, int page, int size) {
        Page<TicketSale> result = ticketSaleRepository.findByLineId(lineId, PageRequest.of(page, size));
        return result.getContent();
    }

    @Override
    public Page<TicketSale> searchTicketSalesAdvancedWithPagination(Long stationId, Long trainId, String operationDate, Long lineId, Double boardingCount, Double revenue, Pageable pageable) {
        return ticketSaleRepository.findByMultipleCriteriaWithPagination(stationId, trainId, operationDate, lineId, boardingCount, revenue, pageable);
    }

    // Excel导入功能实现
    @Override
    public void importStationsFromExcel(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName != null && fileName.toLowerCase().endsWith(".csv")) {
            importStationsFromCSV(file);
        } else {
            importStationsFromXLSX(file);
        }
        
        // 导入完成后自动更新站点坐标
        updateStationCoordinates();
    }
    
    private void importStationsFromXLSX(MultipartFile file) {
        try {
            InputStream inputStream = file.getInputStream();
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            List<Station> stations = new ArrayList<>();
            for (int i = 1; i < sheet.getLastRowNum() + 1; i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    Station station = new Station();
                    
                    // 处理站点id - 检查单元格类型并处理错误值
                    Cell idCell = row.getCell(0);
                    if (idCell != null) {
                        if (idCell.getCellType() == CellType.NUMERIC) {
                            station.setStationId((long) idCell.getNumericCellValue());
                        } else if (idCell.getCellType() == CellType.STRING) {
                            String idStr = idCell.getStringCellValue().trim();
                            if (!idStr.isEmpty() && !idStr.equals("#N/A")) {
                                try {
                                    station.setStationId(Long.parseLong(idStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析站点id: " + idStr + ", 跳过该行");
                                    continue;
                                }
                            } else {
                                System.out.println("站点id为空或错误值: " + idStr + ", 跳过该行");
                                continue;
                            }
                        }
                    }
                    
                    // 处理站点名称
                    Cell nameCell = row.getCell(1);
                    if (nameCell != null) {
                        if (nameCell.getCellType() == CellType.STRING) {
                            String nameStr = nameCell.getStringCellValue().trim();
                            if (nameStr.equals("#N/A")) {
                                nameStr = "";
                            }
                            station.setStationName(nameStr);
                        } else {
                            station.setStationName(String.valueOf(nameCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理站点code - 检查单元格类型并处理错误值
                    Cell codeCell = row.getCell(2);
                    if (codeCell != null) {
                        if (codeCell.getCellType() == CellType.NUMERIC) {
                            station.setStationCode(codeCell.getNumericCellValue());
                        } else if (codeCell.getCellType() == CellType.STRING) {
                            String codeStr = codeCell.getStringCellValue().trim();
                            if (!codeStr.isEmpty() && !codeStr.equals("#N/A")) {
                                try {
                                    station.setStationCode(Double.parseDouble(codeStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析站点code: " + codeStr + ", 设置为0");
                                    station.setStationCode(0.0);
                                }
                            } else {
                                System.out.println("站点code为空或错误值: " + codeStr + ", 设置为0");
                                station.setStationCode(0.0);
                            }
                        }
                    }
                    
                    // 处理站点电报码
                    Cell telecodeCell = row.getCell(3);
                    if (telecodeCell != null) {
                        if (telecodeCell.getCellType() == CellType.STRING) {
                            String telecodeStr = telecodeCell.getStringCellValue().trim();
                            if (telecodeStr.equals("#N/A")) {
                                telecodeStr = "";
                            }
                            station.setStationTelecode(telecodeStr);
                        } else {
                            station.setStationTelecode(String.valueOf(telecodeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理简称
                    Cell abbreviationCell = row.getCell(4);
                    if (abbreviationCell != null) {
                        if (abbreviationCell.getCellType() == CellType.STRING) {
                            String abbreviationStr = abbreviationCell.getStringCellValue().trim();
                            if (abbreviationStr.equals("#N/A")) {
                                abbreviationStr = "";
                            }
                            station.setAbbreviation(abbreviationStr);
                        } else {
                            station.setAbbreviation(String.valueOf(abbreviationCell.getNumericCellValue()));
                        }
                    }
                    
                    stations.add(station);
                }
            }

            stationRepository.saveAll(stations);
            workbook.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("导入站点数据失败: " + e.getMessage());
        }
    }
    
    private void importStationsFromCSV(MultipartFile file) {
        try {
            // 使用InputStreamReader并指定UTF-8编码，自动处理BOM
            BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
            String line;
            boolean isFirstLine = true; // 标题行
            
            // 用于存储列索引
            int idIndex = -1;
            int nameIndex = -1;
            int codeIndex = -1;
            int telecodeIndex = -1;
            int abbreviationIndex = -1;
            
            List<Station> stations = new ArrayList<>();
            
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    // 解析标题行，确定各列的位置
                    String[] headers = line.split(",", -1);
                    for (int i = 0; i < headers.length; i++) {
                        String header = headers[i].trim();
                        // 移除可能的BOM和其他不可见字符
                        header = header.replaceAll("^\\s+|\\s+$", "");
                        // 移除BOM字符（如果存在）
                        if (header.startsWith("\uFEFF")) {
                            header = header.substring(1);
                        }
                        if (header.equals("站点id") || header.equals("stationId")) {
                            idIndex = i;
                        } else if (header.equals("站点名称") || header.equals("stationName")) {
                            nameIndex = i;
                        } else if (header.equals("站点code") || header.equals("stationCode")) {
                            codeIndex = i;
                        } else if (header.equals("站点电报码") || header.equals("stationTelecode")) {
                            telecodeIndex = i;
                        } else if (header.equals("简称") || header.equals("abbreviation")) {
                            abbreviationIndex = i;
                        }
                    }
                    
                    // 验证必需的列是否存在
                    if (idIndex == -1 || nameIndex == -1 || codeIndex == -1 || telecodeIndex == -1 || abbreviationIndex == -1) {
                        throw new RuntimeException("CSV文件缺少必需的列: 站点id, 站点名称, 站点code, 站点电报码, 简称");
                    }
                    
                    isFirstLine = false;
                    continue;
                }
                
                String[] values = line.split(",", -1); // 使用-1确保保留空字段
                if (values.length > Math.max(Math.max(Math.max(Math.max(idIndex, nameIndex), codeIndex), telecodeIndex), abbreviationIndex)) {
                    Station station = new Station();
                    
                    // 处理站点id
                    if (idIndex < values.length) {
                        String idStr = values[idIndex].trim();
                        if (!idStr.isEmpty() && !idStr.equals("#N/A")) {
                            try {
                                station.setStationId(Long.parseLong(idStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析站点id: " + idStr + ", 跳过该行");
                                continue;
                            }
                        } else {
                            System.out.println("站点id为空或错误值: " + idStr + ", 跳过该行");
                            continue;
                        }
                    }
                    
                    // 处理站点名称
                    if (nameIndex < values.length) {
                        String nameStr = values[nameIndex].trim();
                        if (nameStr.equals("#N/A")) {
                            nameStr = "";
                        }
                        station.setStationName(nameStr);
                    }
                    
                    // 处理站点code
                    if (codeIndex < values.length) {
                        String codeStr = values[codeIndex].trim();
                        if (!codeStr.isEmpty() && !codeStr.equals("#N/A")) {
                            try {
                                station.setStationCode(Double.parseDouble(codeStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析站点code: " + codeStr + ", 设置为0");
                                station.setStationCode(0.0);
                            }
                        } else {
                            System.out.println("站点code为空或错误值: " + codeStr + ", 设置为0");
                            station.setStationCode(0.0);
                        }
                    }
                    
                    // 处理站点电报码
                    if (telecodeIndex < values.length) {
                        String telecodeStr = values[telecodeIndex].trim();
                        if (telecodeStr.equals("#N/A")) {
                            telecodeStr = "";
                        }
                        station.setStationTelecode(telecodeStr);
                    }
                    
                    // 处理简称
                    if (abbreviationIndex < values.length) {
                        String abbreviationStr = values[abbreviationIndex].trim();
                        if (abbreviationStr.equals("#N/A")) {
                            abbreviationStr = "";
                        }
                        station.setAbbreviation(abbreviationStr);
                    }
                    
                    stations.add(station);
                }
            }
            
            // 分批保存数据，避免一次性处理大量数据导致内存溢出
            int batchSize = 1000; // 每批处理1000条记录
            for (int i = 0; i < stations.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, stations.size());
                List<Station> batch = stations.subList(i, endIndex);
                stationRepository.saveAll(batch);
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("导入站点数据失败: " + e.getMessage());
        }
    }

    @Override
    public void importTrainsFromExcel(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName != null && fileName.toLowerCase().endsWith(".csv")) {
            importTrainsFromCSV(file);
        } else {
            importTrainsFromXLSX(file);
        }
    }
    
    private void importTrainsFromXLSX(MultipartFile file) {
        try {
            InputStream inputStream = file.getInputStream();
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            List<Train> trains = new ArrayList<>();
            for (int i = 1; i < sheet.getLastRowNum() + 1; i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    Train train = new Train();
                    
                    // 处理列车编码 - 检查单元格类型并处理错误值
                    Cell idCell = row.getCell(0);
                    if (idCell != null) {
                        if (idCell.getCellType() == CellType.NUMERIC) {
                            train.setTrainId((long) idCell.getNumericCellValue());
                        } else if (idCell.getCellType() == CellType.STRING) {
                            String idStr = idCell.getStringCellValue().trim();
                            if (!idStr.isEmpty() && !idStr.equals("#N/A")) {
                                try {
                                    train.setTrainId(Long.parseLong(idStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析列车编码: " + idStr + ", 跳过该行");
                                    continue;
                                }
                            } else {
                                System.out.println("列车编码为空或错误值: " + idStr + ", 跳过该行");
                                continue;
                            }
                        }
                    }
                    
                    // 处理列车代码
                    Cell codeCell = row.getCell(1);
                    if (codeCell != null) {
                        if (codeCell.getCellType() == CellType.STRING) {
                            String codeStr = codeCell.getStringCellValue().trim();
                            if (codeStr.equals("#N/A")) {
                                codeStr = "";
                            }
                            train.setTrainCode(codeStr);
                        } else {
                            train.setTrainCode(String.valueOf(codeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理列车运量 - 检查单元格类型并处理错误值
                    Cell capacityCell = row.getCell(2);
                    if (capacityCell != null) {
                        if (capacityCell.getCellType() == CellType.NUMERIC) {
                            train.setCapacity(capacityCell.getNumericCellValue());
                        } else if (capacityCell.getCellType() == CellType.STRING) {
                            String capacityStr = capacityCell.getStringCellValue().trim();
                            if (!capacityStr.isEmpty() && !capacityStr.equals("#N/A")) {
                                try {
                                    train.setCapacity(Double.parseDouble(capacityStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析列车运量: " + capacityStr + ", 设置为0");
                                    train.setCapacity(0.0);
                                }
                            } else {
                                System.out.println("列车运量为空或错误值: " + capacityStr + ", 设置为0");
                                train.setCapacity(0.0);
                            }
                        }
                    }
                    
                    trains.add(train);
                }
            }

            trainRepository.saveAll(trains);
            workbook.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("导入列车数据失败: " + e.getMessage());
        }
    }
    
    private void importTrainsFromCSV(MultipartFile file) {
        try {
            // 使用InputStreamReader并指定UTF-8编码，自动处理BOM
            BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
            String line;
            boolean isFirstLine = true; // 标题行
            
            // 用于存储列索引
            int idIndex = -1;
            int codeIndex = -1;
            int capacityIndex = -1;
            
            List<Train> trains = new ArrayList<>();
            
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    // 解析标题行，确定各列的位置
                    String[] headers = line.split(",", -1);
                    for (int i = 0; i < headers.length; i++) {
                        String header = headers[i].trim();
                        // 移除可能的BOM和其他不可见字符
                        header = header.replaceAll("^\\s+|\\s+$", "");
                        // 移除BOM字符（如果存在）
                        if (header.startsWith("\uFEFF")) {
                            header = header.substring(1);
                        }
                        if (header.equals("列车编码") || header.equals("trainId")) {
                            idIndex = i;
                        } else if (header.equals("列车代码") || header.equals("trainCode")) {
                            codeIndex = i;
                        } else if (header.equals("列车运量") || header.equals("capacity")) {
                            capacityIndex = i;
                        }
                    }
                    
                    // 验证必需的列是否存在
                    if (idIndex == -1 || codeIndex == -1 || capacityIndex == -1) {
                        throw new RuntimeException("CSV文件缺少必需的列: 列车编码, 列车代码, 列车运量");
                    }
                    
                    isFirstLine = false;
                    continue;
                }
                
                String[] values = line.split(",", -1); // 使用-1确保保留空字段
                if (values.length > Math.max(Math.max(idIndex, codeIndex), capacityIndex)) {
                    Train train = new Train();
                    
                    // 处理列车编码
                    if (idIndex < values.length) {
                        String idStr = values[idIndex].trim();
                        if (!idStr.isEmpty() && !idStr.equals("#N/A")) {
                            try {
                                train.setTrainId(Long.parseLong(idStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析列车编码: " + idStr + ", 跳过该行");
                                continue;
                            }
                        } else {
                            System.out.println("列车编码为空或错误值: " + idStr + ", 跳过该行");
                            continue;
                        }
                    }
                    
                    // 处理列车代码
                    if (codeIndex < values.length) {
                        String codeStr = values[codeIndex].trim();
                        if (codeStr.equals("#N/A")) {
                            codeStr = ""; // 将错误值替换为空字符串
                        }
                        train.setTrainCode(codeStr);
                    }
                    
                    // 处理列车运量
                    if (capacityIndex < values.length) {
                        String capacityStr = values[capacityIndex].trim();
                        if (!capacityStr.isEmpty() && !capacityStr.equals("#N/A")) {
                            try {
                                train.setCapacity(Double.parseDouble(capacityStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析列车运量: " + capacityStr + ", 设置为0");
                                train.setCapacity(0.0);
                            }
                        } else {
                            System.out.println("列车运量为空或错误值: " + capacityStr + ", 设置为0");
                            train.setCapacity(0.0);
                        }
                    }
                    
                    trains.add(train);
                }
            }
            
            // 分批保存数据，避免一次性处理大量数据导致内存溢出
            int batchSize = 1000; // 每批处理1000条记录
            for (int i = 0; i < trains.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, trains.size());
                List<Train> batch = trains.subList(i, endIndex);
                trainRepository.saveAll(batch);
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("导入列车数据失败: " + e.getMessage());
        }
    }

    @Override
    public void importLineStationsFromExcel(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName != null && fileName.toLowerCase().endsWith(".csv")) {
            importLineStationsFromCSV(file);
        } else {
            importLineStationsFromXLSX(file);
        }
    }
    
    private void importLineStationsFromXLSX(MultipartFile file) {
        try {
            InputStream inputStream = file.getInputStream();
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            List<LineStation> lineStations = new ArrayList<>();
            for (int i = 1; i < sheet.getLastRowNum() + 1; i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    LineStation lineStation = new LineStation();
                    
                    // 处理运营线路编码 - 检查单元格类型并处理错误值
                    Cell lineIdCell = row.getCell(0);
                    if (lineIdCell != null) {
                        if (lineIdCell.getCellType() == CellType.NUMERIC) {
                            lineStation.setLineId((long) lineIdCell.getNumericCellValue());
                        } else if (lineIdCell.getCellType() == CellType.STRING) {
                            String lineIdStr = lineIdCell.getStringCellValue().trim();
                            if (!lineIdStr.isEmpty() && !lineIdStr.equals("#N/A")) {
                                try {
                                    lineStation.setLineId(Long.parseLong(lineIdStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析运营线路编码: " + lineIdStr + ", 跳过该行");
                                    continue;
                                }
                            } else {
                                System.out.println("运营线路编码为空或错误值: " + lineIdStr + ", 跳过该行");
                                continue;
                            }
                        }
                    }
                    
                    // 处理站点id - 检查单元格类型并处理错误值
                    Cell stationIdCell = row.getCell(1);
                    if (stationIdCell != null) {
                        if (stationIdCell.getCellType() == CellType.NUMERIC) {
                            lineStation.setStationId((long) stationIdCell.getNumericCellValue());
                        } else if (stationIdCell.getCellType() == CellType.STRING) {
                            String stationIdStr = stationIdCell.getStringCellValue().trim();
                            if (!stationIdStr.isEmpty() && !stationIdStr.equals("#N/A")) {
                                try {
                                    lineStation.setStationId(Long.parseLong(stationIdStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析站点id: " + stationIdStr + ", 跳过该行");
                                    continue;
                                }
                            } else {
                                System.out.println("站点id为空或错误值: " + stationIdStr + ", 跳过该行");
                                continue;
                            }
                        }
                    }
                    
                    // 处理线路站点id - 检查单元格类型并处理错误值
                    Cell lineStationIdCell = row.getCell(2);
                    if (lineStationIdCell != null) {
                        if (lineStationIdCell.getCellType() == CellType.NUMERIC) {
                            lineStation.setLineStationId((long) lineStationIdCell.getNumericCellValue());
                        } else if (lineStationIdCell.getCellType() == CellType.STRING) {
                            String lineStationIdStr = lineStationIdCell.getStringCellValue().trim();
                            if (!lineStationIdStr.isEmpty() && !lineStationIdStr.equals("#N/A")) {
                                try {
                                    lineStation.setLineStationId(Long.parseLong(lineStationIdStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析线路站点id: " + lineStationIdStr + ", 跳过该行");
                                    continue;
                                }
                            } else {
                                System.out.println("线路站点id为空或错误值: " + lineStationIdStr + ", 跳过该行");
                                continue;
                            }
                        }
                    }
                    
                    // 处理运营线路站间距离 - 检查单元格类型并处理错误值
                    Cell distanceCell = row.getCell(3);
                    if (distanceCell != null) {
                        if (distanceCell.getCellType() == CellType.NUMERIC) {
                            lineStation.setDistance(distanceCell.getNumericCellValue());
                        } else if (distanceCell.getCellType() == CellType.STRING) {
                            String distanceStr = distanceCell.getStringCellValue().trim();
                            if (!distanceStr.isEmpty() && !distanceStr.equals("#N/A")) {
                                try {
                                    lineStation.setDistance(Double.parseDouble(distanceStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析运营线路站间距离: " + distanceStr + ", 设置为0");
                                    lineStation.setDistance(0.0);
                                }
                            } else {
                                System.out.println("运营线路站间距离为空或错误值: " + distanceStr + ", 设置为0");
                                lineStation.setDistance(0.0);
                            }
                        }
                    }
                    
                    // 处理是否要停靠 - 检查单元格类型并处理错误值
                    Cell stopFlagCell = row.getCell(4);
                    if (stopFlagCell != null) {
                        if (stopFlagCell.getCellType() == CellType.NUMERIC) {
                            lineStation.setStopFlag(stopFlagCell.getNumericCellValue());
                        } else if (stopFlagCell.getCellType() == CellType.STRING) {
                            String stopFlagStr = stopFlagCell.getStringCellValue().trim();
                            if (!stopFlagStr.isEmpty() && !stopFlagStr.equals("#N/A")) {
                                try {
                                    lineStation.setStopFlag(Double.parseDouble(stopFlagStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析是否要停靠: " + stopFlagStr + ", 设置为0");
                                    lineStation.setStopFlag(0.0);
                                }
                            } else {
                                System.out.println("是否要停靠为空或错误值: " + stopFlagStr + ", 设置为0");
                                lineStation.setStopFlag(0.0);
                            }
                        }
                    }
                    
                    lineStations.add(lineStation);
                }
            }

            lineStationRepository.saveAll(lineStations);
            workbook.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("导入线路站点数据失败: " + e.getMessage());
        }
    }
    
    private void importLineStationsFromCSV(MultipartFile file) {
        try {
            // 使用InputStreamReader并指定UTF-8编码，自动处理BOM
            BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
            String line;
            boolean isFirstLine = true; // 标题行
            
            // 用于存储列索引
            int lineIdIndex = -1;
            int stationIdIndex = -1;
            int lineStationIdIndex = -1;
            int distanceIndex = -1;
            int stopFlagIndex = -1;
            
            List<LineStation> lineStations = new ArrayList<>();
            
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    // 解析标题行，确定各列的位置
                    String[] headers = line.split(",", -1);
                    for (int i = 0; i < headers.length; i++) {
                        String header = headers[i].trim();
                        // 移除可能的BOM和其他不可见字符
                        header = header.replaceAll("^\\s+|\\s+$", "");
                        // 移除BOM字符（如果存在）
                        if (header.startsWith("\uFEFF")) {
                            header = header.substring(1);
                        }
                        if (header.equals("运营线路编码") || header.equals("lineId")) {
                            lineIdIndex = i;
                        } else if (header.equals("站点id") || header.equals("stationId")) {
                            stationIdIndex = i;
                        } else if (header.equals("线路站点id") || header.equals("lineStationId")) {
                            lineStationIdIndex = i;
                        } else if (header.equals("运营线路站间距离") || header.equals("distance")) {
                            distanceIndex = i;
                        } else if (header.equals("是否要停靠") || header.equals("stopFlag")) {
                            stopFlagIndex = i;
                        }
                    }
                    
                    // 验证必需的列是否存在
                    if (lineIdIndex == -1 || stationIdIndex == -1 || lineStationIdIndex == -1 || distanceIndex == -1 || stopFlagIndex == -1) {
                        throw new RuntimeException("CSV文件缺少必需的列: 运营线路编码, 站点id, 线路站点id, 运营线路站间距离, 是否要停靠");
                    }
                    
                    isFirstLine = false;
                    continue;
                }
                
                String[] values = line.split(",", -1); // 使用-1确保保留空字段
                if (values.length > Math.max(Math.max(Math.max(Math.max(lineIdIndex, stationIdIndex), lineStationIdIndex), distanceIndex), stopFlagIndex)) {
                    LineStation lineStation = new LineStation();
                    
                    // 处理运营线路编码
                    if (lineIdIndex < values.length) {
                        String lineIdStr = values[lineIdIndex].trim();
                        if (!lineIdStr.isEmpty() && !lineIdStr.equals("#N/A")) {
                            try {
                                lineStation.setLineId(Long.parseLong(lineIdStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析运营线路编码: " + lineIdStr + ", 跳过该行");
                                continue;
                            }
                        } else {
                            System.out.println("运营线路编码为空或错误值: " + lineIdStr + ", 跳过该行");
                            continue;
                        }
                    }
                    
                    // 处理站点id
                    if (stationIdIndex < values.length) {
                        String stationIdStr = values[stationIdIndex].trim();
                        if (!stationIdStr.isEmpty() && !stationIdStr.equals("#N/A")) {
                            try {
                                lineStation.setStationId(Long.parseLong(stationIdStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析站点id: " + stationIdStr + ", 跳过该行");
                                continue;
                            }
                        } else {
                            System.out.println("站点id为空或错误值: " + stationIdStr + ", 跳过该行");
                            continue;
                        }
                    }
                    
                    // 处理线路站点id
                    if (lineStationIdIndex < values.length) {
                        String lineStationIdStr = values[lineStationIdIndex].trim();
                        if (!lineStationIdStr.isEmpty() && !lineStationIdStr.equals("#N/A")) {
                            try {
                                lineStation.setLineStationId(Long.parseLong(lineStationIdStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析线路站点id: " + lineStationIdStr + ", 跳过该行");
                                continue;
                            }
                        } else {
                            System.out.println("线路站点id为空或错误值: " + lineStationIdStr + ", 跳过该行");
                            continue;
                        }
                    }
                    
                    // 处理运营线路站间距离
                    if (distanceIndex < values.length) {
                        String distanceStr = values[distanceIndex].trim();
                        if (!distanceStr.isEmpty() && !distanceStr.equals("#N/A")) {
                            try {
                                lineStation.setDistance(Double.parseDouble(distanceStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析运营线路站间距离: " + distanceStr + ", 设置为0");
                                lineStation.setDistance(0.0);
                            }
                        } else {
                            System.out.println("运营线路站间距离为空或错误值: " + distanceStr + ", 设置为0");
                            lineStation.setDistance(0.0);
                        }
                    }
                    
                    // 处理是否要停靠
                    if (stopFlagIndex < values.length) {
                        String stopFlagStr = values[stopFlagIndex].trim();
                        if (!stopFlagStr.isEmpty() && !stopFlagStr.equals("#N/A")) {
                            try {
                                lineStation.setStopFlag(Double.parseDouble(stopFlagStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析是否要停靠: " + stopFlagStr + ", 设置为0");
                                lineStation.setStopFlag(0.0);
                            }
                        } else {
                            System.out.println("是否要停靠为空或错误值: " + stopFlagStr + ", 设置为0");
                            lineStation.setStopFlag(0.0);
                        }
                    }
                    
                    lineStations.add(lineStation);
                }
            }
            
            // 分批保存数据，避免一次性处理大量数据导致内存溢出
            int batchSize = 1000; // 每批处理1000条记录
            for (int i = 0; i < lineStations.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, lineStations.size());
                List<LineStation> batch = lineStations.subList(i, endIndex);
                lineStationRepository.saveAll(batch);
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("导入线路站点数据失败: " + e.getMessage());
        }
    }

    @Override
    public void importTicketSalesFromExcel(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName != null && fileName.toLowerCase().endsWith(".csv")) {
            importTicketSalesFromCSV(file);
        } else {
            importTicketSalesFromXLSX(file);
        }
        
        // 导入完成后自动计算并设置站点客流数据
        calculateAndSetStationPassengerVolume();
    }
    
    private void importTicketSalesFromXLSX(MultipartFile file) {
        try {
            InputStream inputStream = file.getInputStream();
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            List<TicketSale> ticketSales = new ArrayList<>();
            for (int i = 1; i < sheet.getLastRowNum() + 1; i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    TicketSale ticketSale = new TicketSale();
                    
                    // 处理序号(作为ID) - 检查单元格类型并处理错误值
                    Cell idCell = row.getCell(0);
                    if (idCell != null) {
                        if (idCell.getCellType() == CellType.NUMERIC) {
                            ticketSale.setId((long) idCell.getNumericCellValue());
                        } else if (idCell.getCellType() == CellType.STRING) {
                            String idStr = idCell.getStringCellValue().trim();
                            if (!idStr.isEmpty() && !idStr.equals("#N/A")) {
                                try {
                                    ticketSale.setId(Long.parseLong(idStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析序号: " + idStr + ", 跳过该行");
                                    continue;
                                }
                            } else {
                                System.out.println("序号为空或错误值: " + idStr + ", 跳过该行");
                                continue;
                            }
                        }
                    }
                    
                    // 处理运营线路编码(LineId)
                    Cell lineIdCell = row.getCell(1);
                    if (lineIdCell != null) {
                        if (lineIdCell.getCellType() == CellType.NUMERIC) {
                            ticketSale.setLineId((long) lineIdCell.getNumericCellValue());
                        } else if (lineIdCell.getCellType() == CellType.STRING) {
                            String lineIdStr = lineIdCell.getStringCellValue().trim();
                            if (!lineIdStr.isEmpty() && !lineIdStr.equals("#N/A")) {
                                try {
                                    ticketSale.setLineId(Long.parseLong(lineIdStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析运营线路编码: " + lineIdStr + ", 跳过该行");
                                    continue;
                                }
                            } else {
                                System.out.println("运营线路编码为空或错误值: " + lineIdStr + ", 跳过该行");
                                continue;
                            }
                        }
                    }
                    
                    // 处理列车编码(TrainId)
                    Cell trainIdCell = row.getCell(2);
                    if (trainIdCell != null) {
                        if (trainIdCell.getCellType() == CellType.NUMERIC) {
                            ticketSale.setTrainId((long) trainIdCell.getNumericCellValue());
                        } else if (trainIdCell.getCellType() == CellType.STRING) {
                            String trainIdStr = trainIdCell.getStringCellValue().trim();
                            if (!trainIdStr.isEmpty() && !trainIdStr.equals("#N/A")) {
                                try {
                                    ticketSale.setTrainId(Long.parseLong(trainIdStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析列车编码: " + trainIdStr + ", 跳过该行");
                                    continue;
                                }
                            } else {
                                System.out.println("列车编码为空或错误值: " + trainIdStr + ", 跳过该行");
                                continue;
                            }
                        }
                    }
                    
                    // 处理站点id(StationId)
                    Cell stationIdCell = row.getCell(3);
                    if (stationIdCell != null) {
                        if (stationIdCell.getCellType() == CellType.NUMERIC) {
                            ticketSale.setStationId((long) stationIdCell.getNumericCellValue());
                        } else if (stationIdCell.getCellType() == CellType.STRING) {
                            String stationIdStr = stationIdCell.getStringCellValue().trim();
                            if (!stationIdStr.isEmpty() && !stationIdStr.equals("#N/A")) {
                                try {
                                    ticketSale.setStationId(Long.parseLong(stationIdStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析站点id: " + stationIdStr + ", 跳过该行");
                                    continue;
                                }
                            } else {
                                System.out.println("站点id为空或错误值: " + stationIdStr + ", 跳过该行");
                                continue;
                            }
                        }
                    }
                    
                    // 处理运行日期(OperationDate)
                    Cell operationDateCell = row.getCell(4);
                    if (operationDateCell != null) {
                        if (operationDateCell.getCellType() == CellType.STRING) {
                            String dateStr = operationDateCell.getStringCellValue().trim();
                            if (dateStr.equals("#N/A")) {
                                dateStr = "";
                            }
                            ticketSale.setOperationDate(dateStr);
                        } else {
                            ticketSale.setOperationDate(String.valueOf(operationDateCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理到达时间(ArrivalTime)
                    Cell arrivalTimeCell = row.getCell(5);
                    if (arrivalTimeCell != null) {
                        if (arrivalTimeCell.getCellType() == CellType.STRING) {
                            String timeStr = arrivalTimeCell.getStringCellValue().trim();
                            if (timeStr.equals("#N/A")) {
                                timeStr = "";
                            }
                            ticketSale.setArrivalTime(timeStr);
                        } else {
                            ticketSale.setArrivalTime(String.valueOf(arrivalTimeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理出发时间(DepartureTime)
                    Cell departureTimeCell = row.getCell(6);
                    if (departureTimeCell != null) {
                        if (departureTimeCell.getCellType() == CellType.STRING) {
                            String timeStr = departureTimeCell.getStringCellValue().trim();
                            if (timeStr.equals("#N/A")) {
                                timeStr = "";
                            }
                            ticketSale.setDepartureTime(timeStr);
                        } else {
                            ticketSale.setDepartureTime(String.valueOf(departureTimeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理上客量(BoardingCount)
                    Cell boardingCountCell = row.getCell(7);
                    if (boardingCountCell != null) {
                        if (boardingCountCell.getCellType() == CellType.NUMERIC) {
                            ticketSale.setBoardingCount(boardingCountCell.getNumericCellValue());
                        } else if (boardingCountCell.getCellType() == CellType.STRING) {
                            String boardingCountStr = boardingCountCell.getStringCellValue().trim();
                            if (!boardingCountStr.isEmpty() && !boardingCountStr.equals("#N/A")) {
                                try {
                                    ticketSale.setBoardingCount(Double.parseDouble(boardingCountStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析上客量: " + boardingCountStr + ", 设置为0");
                                    ticketSale.setBoardingCount(0.0);
                                }
                            } else {
                                System.out.println("上客量为空或错误值: " + boardingCountStr + ", 设置为0");
                                ticketSale.setBoardingCount(0.0);
                            }
                        }
                    }
                    
                    // 处理下客量(AlightingCount)
                    Cell alightingCountCell = row.getCell(8);
                    if (alightingCountCell != null) {
                        if (alightingCountCell.getCellType() == CellType.NUMERIC) {
                            ticketSale.setAlightingCount(alightingCountCell.getNumericCellValue());
                        } else if (alightingCountCell.getCellType() == CellType.STRING) {
                            String alightingCountStr = alightingCountCell.getStringCellValue().trim();
                            if (!alightingCountStr.isEmpty() && !alightingCountStr.equals("#N/A")) {
                                try {
                                    ticketSale.setAlightingCount(Double.parseDouble(alightingCountStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析下客量: " + alightingCountStr + ", 设置为0");
                                    ticketSale.setAlightingCount(0.0);
                                }
                            } else {
                                System.out.println("下客量为空或错误值: " + alightingCountStr + ", 设置为0");
                                ticketSale.setAlightingCount(0.0);
                            }
                        }
                    }
                    
                    // 处理车票类型(TicketType)
                    Cell ticketTypeCell = row.getCell(9);
                    if (ticketTypeCell != null) {
                        if (ticketTypeCell.getCellType() == CellType.STRING) {
                            String typeStr = ticketTypeCell.getStringCellValue().trim();
                            if (typeStr.equals("#N/A")) {
                                typeStr = "";
                            }
                            ticketSale.setTicketType(typeStr);
                        } else {
                            ticketSale.setTicketType(String.valueOf(ticketTypeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理车票价格(TicketPrice)
                    Cell ticketPriceCell = row.getCell(10);
                    if (ticketPriceCell != null) {
                        if (ticketPriceCell.getCellType() == CellType.NUMERIC) {
                            ticketSale.setTicketPrice(ticketPriceCell.getNumericCellValue());
                        } else if (ticketPriceCell.getCellType() == CellType.STRING) {
                            String priceStr = ticketPriceCell.getStringCellValue().trim();
                            if (!priceStr.isEmpty() && !priceStr.equals("#N/A")) {
                                try {
                                    ticketSale.setTicketPrice(Double.parseDouble(priceStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析车票价格: " + priceStr + ", 设置为0");
                                    ticketSale.setTicketPrice(0.0);
                                }
                            } else {
                                System.out.println("车票价格为空或错误值: " + priceStr + ", 设置为0");
                                ticketSale.setTicketPrice(0.0);
                            }
                        }
                    }
                    
                    // 处理座位类型编码(SeatTypeCode)
                    Cell seatTypeCodeCell = row.getCell(11);
                    if (seatTypeCodeCell != null) {
                        if (seatTypeCodeCell.getCellType() == CellType.STRING) {
                            String codeStr = seatTypeCodeCell.getStringCellValue().trim();
                            if (codeStr.equals("#N/A")) {
                                codeStr = "";
                            }
                            ticketSale.setSeatTypeCode(codeStr);
                        } else {
                            ticketSale.setSeatTypeCode(String.valueOf(seatTypeCodeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理起点站电报码(OriginStationCode)
                    Cell originCodeCell = row.getCell(12);
                    if (originCodeCell != null) {
                        if (originCodeCell.getCellType() == CellType.STRING) {
                            String codeStr = originCodeCell.getStringCellValue().trim();
                            if (codeStr.equals("#N/A")) {
                                codeStr = "";
                            }
                            ticketSale.setOriginStationCode(codeStr);
                        } else {
                            ticketSale.setOriginStationCode(String.valueOf(originCodeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理终到站电报码(DestinationStationCode)
                    Cell destCodeCell = row.getCell(13);
                    if (destCodeCell != null) {
                        if (destCodeCell.getCellType() == CellType.STRING) {
                            String codeStr = destCodeCell.getStringCellValue().trim();
                            if (codeStr.equals("#N/A")) {
                                codeStr = "";
                            }
                            ticketSale.setDestinationStationCode(codeStr);
                        } else {
                            ticketSale.setDestinationStationCode(String.valueOf(destCodeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理列车等级码(TrainGradeCode)
                    Cell gradeCodeCell = row.getCell(14);
                    if (gradeCodeCell != null) {
                        if (gradeCodeCell.getCellType() == CellType.STRING) {
                            String codeStr = gradeCodeCell.getStringCellValue().trim();
                            if (codeStr.equals("#N/A")) {
                                codeStr = "";
                            }
                            ticketSale.setTrainGradeCode(codeStr);
                        } else {
                            ticketSale.setTrainGradeCode(String.valueOf(gradeCodeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理列车类型码(TrainTypeCode)
                    Cell typeCodeCell = row.getCell(15);
                    if (typeCodeCell != null) {
                        if (typeCodeCell.getCellType() == CellType.STRING) {
                            String codeStr = typeCodeCell.getStringCellValue().trim();
                            if (codeStr.equals("#N/A")) {
                                codeStr = "";
                            }
                            ticketSale.setTrainTypeCode(codeStr);
                        } else {
                            ticketSale.setTrainTypeCode(String.valueOf(typeCodeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理售票站(TicketOffice)
                    Cell officeCell = row.getCell(16);
                    if (officeCell != null) {
                        if (officeCell.getCellType() == CellType.STRING) {
                            String officeStr = officeCell.getStringCellValue().trim();
                            if (officeStr.equals("#N/A")) {
                                officeStr = "";
                            }
                            ticketSale.setTicketOffice(officeStr);
                        } else {
                            ticketSale.setTicketOffice(String.valueOf(officeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理最远到达站(FarthestDestination)
                    Cell farthestDestCell = row.getCell(17);
                    if (farthestDestCell != null) {
                        if (farthestDestCell.getCellType() == CellType.STRING) {
                            String destStr = farthestDestCell.getStringCellValue().trim();
                            if (destStr.equals("#N/A")) {
                                destStr = "";
                            }
                            ticketSale.setFarthestDestination(destStr);
                        } else {
                            ticketSale.setFarthestDestination(String.valueOf(farthestDestCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理售票时间(TicketSaleTime)
                    Cell saleTimeCell = row.getCell(18);
                    if (saleTimeCell != null) {
                        if (saleTimeCell.getCellType() == CellType.STRING) {
                            String timeStr = saleTimeCell.getStringCellValue().trim();
                            if (timeStr.equals("#N/A")) {
                                timeStr = "";
                            }
                            ticketSale.setTicketSaleTime(timeStr);
                        } else {
                            ticketSale.setTicketSaleTime(String.valueOf(saleTimeCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理到达站(ArrivalStation)
                    Cell arrivalStationCell = row.getCell(19);
                    if (arrivalStationCell != null) {
                        if (arrivalStationCell.getCellType() == CellType.STRING) {
                            String stationStr = arrivalStationCell.getStringCellValue().trim();
                            if (stationStr.equals("#N/A")) {
                                stationStr = "";
                            }
                            ticketSale.setArrivalStation(stationStr);
                        } else {
                            ticketSale.setArrivalStation(String.valueOf(arrivalStationCell.getNumericCellValue()));
                        }
                    }
                    
                    // 处理收入(Revenue)
                    Cell revenueCell = row.getCell(20);
                    if (revenueCell != null) {
                        if (revenueCell.getCellType() == CellType.NUMERIC) {
                            ticketSale.setRevenue(revenueCell.getNumericCellValue());
                        } else if (revenueCell.getCellType() == CellType.STRING) {
                            String revenueStr = revenueCell.getStringCellValue().trim();
                            if (!revenueStr.isEmpty() && !revenueStr.equals("#N/A")) {
                                try {
                                    ticketSale.setRevenue(Double.parseDouble(revenueStr));
                                } catch (NumberFormatException e) {
                                    System.out.println("无法解析收入: " + revenueStr + ", 设置为0");
                                    ticketSale.setRevenue(0.0);
                                }
                            } else {
                                System.out.println("收入为空或错误值: " + revenueStr + ", 设置为0");
                                ticketSale.setRevenue(0.0);
                            }
                        }
                    }
                    
                    ticketSales.add(ticketSale);
                }
            }

            ticketSaleRepository.saveAll(ticketSales);
            workbook.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("导入票务销售数据失败: " + e.getMessage());
        }
    }
    
    private void importTicketSalesFromCSV(MultipartFile file) {
        try {
            // 使用InputStreamReader并指定UTF-8编码，自动处理BOM
            BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
            String line;
            boolean isFirstLine = true; // 标题行
            
            // 用于存储列索引
            int idIndex = -1;
            int lineIdIndex = -1;
            int trainIdIndex = -1;
            int stationIdIndex = -1;
            int operationDateIndex = -1;
            int arrivalTimeIndex = -1;
            int departureTimeIndex = -1;
            int boardingCountIndex = -1;
            int alightingCountIndex = -1;
            int ticketTypeIndex = -1;
            int ticketPriceIndex = -1;
            int seatTypeCodeIndex = -1;
            int originStationCodeIndex = -1;
            int destinationStationCodeIndex = -1;
            int trainGradeCodeIndex = -1;
            int trainTypeCodeIndex = -1;
            int ticketOfficeIndex = -1;
            int farthestDestinationIndex = -1;
            int ticketSaleTimeIndex = -1;
            int arrivalStationIndex = -1;
            int revenueIndex = -1;
            
            List<TicketSale> ticketSales = new ArrayList<>();
            
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    // 解析标题行，确定各列的位置
                    String[] headers = line.split(",", -1);
                    for (int i = 0; i < headers.length; i++) {
                        String header = headers[i].trim();
                        // 移除可能的BOM和其他不可见字符
                        header = header.replaceAll("^\\s+|\\s+$", "");
                        // 移除BOM字符（如果存在）
                        if (header.startsWith("\uFEFF")) {
                            header = header.substring(1);
                        }
                        if (header.equals("序号") || header.equals("id")) {
                            idIndex = i;
                        } else if (header.equals("运营线路编码") || header.equals("lineId")) {
                            lineIdIndex = i;
                        } else if (header.equals("列车编码") || header.equals("trainId")) {
                            trainIdIndex = i;
                        } else if (header.equals("站点id") || header.equals("stationId")) {
                            stationIdIndex = i;
                        } else if (header.equals("运行日期") || header.equals("operationDate")) {
                            operationDateIndex = i;
                        } else if (header.equals("到达时间") || header.equals("arrivalTime")) {
                            arrivalTimeIndex = i;
                        } else if (header.equals("出发时间") || header.equals("departureTime")) {
                            departureTimeIndex = i;
                        } else if (header.equals("上客量") || header.equals("boardingCount")) {
                            boardingCountIndex = i;
                        } else if (header.equals("下客量") || header.equals("alightingCount")) {
                            alightingCountIndex = i;
                        } else if (header.equals("车票类型") || header.equals("ticketType")) {
                            ticketTypeIndex = i;
                        } else if (header.equals("车票价格") || header.equals("ticketPrice")) {
                            ticketPriceIndex = i;
                        } else if (header.equals("座位类型编码") || header.equals("seatTypeCode")) {
                            seatTypeCodeIndex = i;
                        } else if (header.equals("起点站电报码") || header.equals("originStationCode")) {
                            originStationCodeIndex = i;
                        } else if (header.equals("终到站电报码") || header.equals("destinationStationCode")) {
                            destinationStationCodeIndex = i;
                        } else if (header.equals("列车等级码") || header.equals("trainGradeCode")) {
                            trainGradeCodeIndex = i;
                        } else if (header.equals("列车类型码") || header.equals("trainTypeCode")) {
                            trainTypeCodeIndex = i;
                        } else if (header.equals("售票站") || header.equals("ticketOffice")) {
                            ticketOfficeIndex = i;
                        } else if (header.equals("最远到达站") || header.equals("farthestDestination")) {
                            farthestDestinationIndex = i;
                        } else if (header.equals("售票时间") || header.equals("ticketSaleTime")) {
                            ticketSaleTimeIndex = i;
                        } else if (header.equals("到达站") || header.equals("arrivalStation")) {
                            arrivalStationIndex = i;
                        } else if (header.equals("收入") || header.equals("revenue")) {
                            revenueIndex = i;
                        }
                    }
                    
                    // 验证必需的列是否存在
                    if (idIndex == -1 || lineIdIndex == -1 || trainIdIndex == -1 || stationIdIndex == -1) {
                        throw new RuntimeException("CSV文件缺少必需的列: 序号, 运营线路编码, 列车编码, 站点id");
                    }
                    
                    isFirstLine = false;
                    continue;
                }
                
                String[] values = line.split(",", -1); // 使用-1确保保留空字段
                // 计算最大索引值
                int[] indices = {idIndex, lineIdIndex, trainIdIndex, stationIdIndex, operationDateIndex,
                                 arrivalTimeIndex, departureTimeIndex, boardingCountIndex, alightingCountIndex,
                                 ticketTypeIndex, ticketPriceIndex, seatTypeCodeIndex, originStationCodeIndex,
                                 destinationStationCodeIndex, trainGradeCodeIndex, trainTypeCodeIndex,
                                 ticketOfficeIndex, farthestDestinationIndex, ticketSaleTimeIndex,
                                 arrivalStationIndex, revenueIndex};
                int maxIndex = -1;
                for (int index : indices) {
                    if (index > maxIndex) {
                        maxIndex = index;
                    }
                }
                if (values.length > maxIndex) {
                    TicketSale ticketSale = new TicketSale();
                    
                    // 处理序号(作为ID)
                    if (idIndex < values.length) {
                        String idStr = values[idIndex].trim();
                        if (!idStr.isEmpty() && !idStr.equals("#N/A")) {
                            try {
                                ticketSale.setId(Long.parseLong(idStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析序号: " + idStr + ", 跳过该行");
                                continue;
                            }
                        } else {
                            System.out.println("序号为空或错误值: " + idStr + ", 跳过该行");
                            continue;
                        }
                    }
                    
                    // 处理运营线路编码
                    if (lineIdIndex < values.length) {
                        String lineIdStr = values[lineIdIndex].trim();
                        if (!lineIdStr.isEmpty() && !lineIdStr.equals("#N/A")) {
                            try {
                                ticketSale.setLineId(Long.parseLong(lineIdStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析运营线路编码: " + lineIdStr + ", 跳过该行");
                                continue;
                            }
                        } else {
                            System.out.println("运营线路编码为空或错误值: " + lineIdStr + ", 跳过该行");
                            continue;
                        }
                    }
                    
                    // 处理列车编码
                    if (trainIdIndex < values.length) {
                        String trainIdStr = values[trainIdIndex].trim();
                        if (!trainIdStr.isEmpty() && !trainIdStr.equals("#N/A")) {
                            try {
                                ticketSale.setTrainId(Long.parseLong(trainIdStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析列车编码: " + trainIdStr + ", 跳过该行");
                                continue;
                            }
                        } else {
                            System.out.println("列车编码为空或错误值: " + trainIdStr + ", 跳过该行");
                            continue;
                        }
                    }
                    
                    // 处理站点id
                    if (stationIdIndex < values.length) {
                        String stationIdStr = values[stationIdIndex].trim();
                        if (!stationIdStr.isEmpty() && !stationIdStr.equals("#N/A")) {
                            try {
                                ticketSale.setStationId(Long.parseLong(stationIdStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析站点id: " + stationIdStr + ", 跳过该行");
                                continue;
                            }
                        } else {
                            System.out.println("站点id为空或错误值: " + stationIdStr + ", 跳过该行");
                            continue;
                        }
                    }
                    
                    // 处理运行日期
                    if (operationDateIndex < values.length) {
                        String operationDateStr = values[operationDateIndex].trim();
                        if (operationDateStr.equals("#N/A")) {
                            operationDateStr = "";
                        }
                        ticketSale.setOperationDate(operationDateStr);
                    }
                    
                    // 处理到达时间
                    if (arrivalTimeIndex < values.length) {
                        String arrivalTimeStr = values[arrivalTimeIndex].trim();
                        if (arrivalTimeStr.equals("#N/A")) {
                            arrivalTimeStr = "";
                        }
                        ticketSale.setArrivalTime(arrivalTimeStr);
                    }
                    
                    // 处理出发时间
                    if (departureTimeIndex < values.length) {
                        String departureTimeStr = values[departureTimeIndex].trim();
                        if (departureTimeStr.equals("#N/A")) {
                            departureTimeStr = "";
                        }
                        ticketSale.setDepartureTime(departureTimeStr);
                    }
                    
                    // 处理上客量
                    if (boardingCountIndex < values.length) {
                        String boardingCountStr = values[boardingCountIndex].trim();
                        if (!boardingCountStr.isEmpty() && !boardingCountStr.equals("#N/A")) {
                            try {
                                ticketSale.setBoardingCount(Double.parseDouble(boardingCountStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析上客量: " + boardingCountStr + ", 设置为0");
                                ticketSale.setBoardingCount(0.0);
                            }
                        } else {
                            System.out.println("上客量为空或错误值: " + boardingCountStr + ", 设置为0");
                            ticketSale.setBoardingCount(0.0);
                        }
                    }
                    
                    // 处理下客量
                    if (alightingCountIndex < values.length) {
                        String alightingCountStr = values[alightingCountIndex].trim();
                        if (!alightingCountStr.isEmpty() && !alightingCountStr.equals("#N/A")) {
                            try {
                                ticketSale.setAlightingCount(Double.parseDouble(alightingCountStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析下客量: " + alightingCountStr + ", 设置为0");
                                ticketSale.setAlightingCount(0.0);
                            }
                        } else {
                            System.out.println("下客量为空或错误值: " + alightingCountStr + ", 设置为0");
                            ticketSale.setAlightingCount(0.0);
                        }
                    }
                    
                    // 处理车票类型
                    if (ticketTypeIndex < values.length) {
                        String ticketTypeStr = values[ticketTypeIndex].trim();
                        if (ticketTypeStr.equals("#N/A")) {
                            ticketTypeStr = "";
                        }
                        ticketSale.setTicketType(ticketTypeStr);
                    }
                    
                    // 处理车票价格
                    if (ticketPriceIndex < values.length) {
                        String ticketPriceStr = values[ticketPriceIndex].trim();
                        if (!ticketPriceStr.isEmpty() && !ticketPriceStr.equals("#N/A")) {
                            try {
                                ticketSale.setTicketPrice(Double.parseDouble(ticketPriceStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析车票价格: " + ticketPriceStr + ", 设置为0");
                                ticketSale.setTicketPrice(0.0);
                            }
                        } else {
                            System.out.println("车票价格为空或错误值: " + ticketPriceStr + ", 设置为0");
                            ticketSale.setTicketPrice(0.0);
                        }
                    }
                    
                    // 处理座位类型编码
                    if (seatTypeCodeIndex < values.length) {
                        String seatTypeCodeStr = values[seatTypeCodeIndex].trim();
                        if (seatTypeCodeStr.equals("#N/A")) {
                            seatTypeCodeStr = "";
                        }
                        ticketSale.setSeatTypeCode(seatTypeCodeStr);
                    }
                    
                    // 处理起点站电报码
                    if (originStationCodeIndex < values.length) {
                        String originCodeStr = values[originStationCodeIndex].trim();
                        if (originCodeStr.equals("#N/A")) {
                            originCodeStr = "";
                        }
                        ticketSale.setOriginStationCode(originCodeStr);
                    }
                    
                    // 处理终到站电报码
                    if (destinationStationCodeIndex < values.length) {
                        String destCodeStr = values[destinationStationCodeIndex].trim();
                        if (destCodeStr.equals("#N/A")) {
                            destCodeStr = "";
                        }
                        ticketSale.setDestinationStationCode(destCodeStr);
                    }
                    
                    // 处理列车等级码
                    if (trainGradeCodeIndex < values.length) {
                        String gradeCodeStr = values[trainGradeCodeIndex].trim();
                        if (gradeCodeStr.equals("#N/A")) {
                            gradeCodeStr = "";
                        }
                        ticketSale.setTrainGradeCode(gradeCodeStr);
                    }
                    
                    // 处理列车类型码
                    if (trainTypeCodeIndex < values.length) {
                        String typeCodeStr = values[trainTypeCodeIndex].trim();
                        if (typeCodeStr.equals("#N/A")) {
                            typeCodeStr = "";
                        }
                        ticketSale.setTrainTypeCode(typeCodeStr);
                    }
                    
                    // 处理售票站
                    if (ticketOfficeIndex < values.length) {
                        String officeStr = values[ticketOfficeIndex].trim();
                        if (officeStr.equals("#N/A")) {
                            officeStr = "";
                        }
                        ticketSale.setTicketOffice(officeStr);
                    }
                    
                    // 处理最远到达站
                    if (farthestDestinationIndex < values.length) {
                        String farthestDestStr = values[farthestDestinationIndex].trim();
                        if (farthestDestStr.equals("#N/A")) {
                            farthestDestStr = "";
                        }
                        ticketSale.setFarthestDestination(farthestDestStr);
                    }
                    
                    // 处理售票时间
                    if (ticketSaleTimeIndex < values.length) {
                        String saleTimeStr = values[ticketSaleTimeIndex].trim();
                        if (saleTimeStr.equals("#N/A")) {
                            saleTimeStr = "";
                        }
                        ticketSale.setTicketSaleTime(saleTimeStr);
                    }
                    
                    // 处理到达站
                    if (arrivalStationIndex < values.length) {
                        String arrivalStationStr = values[arrivalStationIndex].trim();
                        if (arrivalStationStr.equals("#N/A")) {
                            arrivalStationStr = "";
                        }
                        ticketSale.setArrivalStation(arrivalStationStr);
                    }
                    
                    // 处理收入
                    if (revenueIndex < values.length) {
                        String revenueStr = values[revenueIndex].trim();
                        if (!revenueStr.isEmpty() && !revenueStr.equals("#N/A")) {
                            try {
                                ticketSale.setRevenue(Double.parseDouble(revenueStr));
                            } catch (NumberFormatException e) {
                                System.out.println("无法解析收入: " + revenueStr + ", 设置为0");
                                ticketSale.setRevenue(0.0);
                            }
                        } else {
                            System.out.println("收入为空或错误值: " + revenueStr + ", 设置为0");
                            ticketSale.setRevenue(0.0);
                        }
                    }
                    
                    ticketSales.add(ticketSale);
                }
            }
            
            // 分批保存数据，避免一次性处理大量数据导致内存溢出
            int batchSize = 1000; // 每批处理1000条记录
            for (int i = 0; i < ticketSales.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, ticketSales.size());
                List<TicketSale> batch = ticketSales.subList(i, endIndex);
                ticketSaleRepository.saveAll(batch);
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("导入票务销售数据失败: " + e.getMessage());
        }
    }
    
    @Override
    public long getStationCount() {
        return stationRepository.count();
    }

    @Override
    public long getTrainCount() {
        return trainRepository.count();
    }

    @Override
    public long getLineStationCount() {
        return lineStationRepository.count();
    }

    @Override
    public long getTicketSaleCount() {
        return ticketSaleRepository.count();
    }
    
    @Override
    public List<Long> getUniqueLineIds() {
        return lineStationRepository.findAllDistinctLineIds();
    }
    
    @Override
    public List<Map<String, Object>> getAllLines() {
        List<Map<String, Object>> lines = new ArrayList<>();
        
        try {
            // 获取所有线路信息
            List<Long> uniqueLineIds = lineStationRepository.findAllDistinctLineIds();
            
            // 为每个线路ID获取详细信息
            for (Long lineId : uniqueLineIds) {
                Map<String, Object> lineInfo = new HashMap<>();
                lineInfo.put("id", lineId);
                
                // 尝试从线路表中获取线路名称
                com.railway.analysis.entity.Line line = lineRepository.findById(lineId).orElse(null);
                if (line != null && line.getLineName() != null) {
                    lineInfo.put("name", line.getLineName());
                } else {
                    // 如果在线路表中找不到，使用默认名称
                    lineInfo.put("name", "线路" + lineId);
                }
                
                lines.add(lineInfo);
            }
        } catch (Exception e) {
            System.out.println("获取线路信息失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return lines;
    }
    
    @Override
    public List<Map<String, Object>> getLinesByDate(String date) {
        List<Map<String, Object>> lines = new ArrayList<>();
        
        try {
            System.out.println("查询日期: " + date);
            
            // 获取指定日期下有记录的线路ID
            List<Long> lineIds = ticketSaleRepository.findLineIdsByDate(date);
            
            System.out.println("查询到的线路ID数量: " + lineIds.size());
            System.out.println("查询到的线路ID: " + lineIds);
            

            
            // 为每个线路ID获取详细信息
            for (Long lineId : lineIds) {
                Map<String, Object> lineInfo = new HashMap<>();
                lineInfo.put("id", lineId);
                
                // 尝试从线路表中获取线路名称
                com.railway.analysis.entity.Line line = lineRepository.findById(lineId).orElse(null);
                if (line != null && line.getLineName() != null) {
                    lineInfo.put("name", line.getLineName());
                } else {
                    // 如果在线路表中找不到，使用默认名称
                    lineInfo.put("name", "线路" + lineId);
                }
                
                lines.add(lineInfo);
            }
        } catch (Exception e) {
            System.out.println("按日期获取线路信息失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("最终返回的线路数量: " + lines.size());
        return lines;
    }
    
    @Override
    public long getLineStationCountByLineId(Long lineId) {
        if (lineId == null) {
            return 0;
        }
        return lineStationRepository.countByLineId(lineId);
    }
    
    @Override
    public Map<String, Object> geocodeStation(String stationName) {
        try {
            // 构建高德地图地理编码API请求URL
            // 如果站点名称不以"站"结尾，则添加"站"字以提高识别准确率
            String formattedStationName = stationName;
            if (!stationName.trim().endsWith("站")) {
                formattedStationName = stationName + "站";
            }
            String encodedStationName = URLEncoder.encode(formattedStationName, StandardCharsets.UTF_8);
            String url = String.format(
                "https://restapi.amap.com/v3/geocode/geo?address=%s&key=%s", 
                encodedStationName, AMAP_API_KEY
            );
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
            
            HttpResponse<String> response = httpClient.send(request, 
                HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                JsonNode rootNode = objectMapper.readTree(response.body());
                String status = rootNode.path("status").asText();
                
                if ("1".equals(status)) {
                    JsonNode geocodes = rootNode.path("geocodes");
                    if (geocodes.isArray() && geocodes.size() > 0) {
                        JsonNode firstLocation = geocodes.get(0);
                        String location = firstLocation.path("location").asText();
                        
                        if (location != null && !location.isEmpty()) {
                            String[] coords = location.split(",");
                            if (coords.length == 2) {
                                Map<String, Object> result = new HashMap<>();
                                result.put("longitude", Double.parseDouble(coords[0]));
                                result.put("latitude", Double.parseDouble(coords[1]));
                                result.put("formatted_address", firstLocation.path("formatted_address").asText());
                                return result;
                            }
                        }
                    }
                }
            }
            
            // 如果API调用失败或未找到结果，返回null
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    @Override
    public void updateStationCoordinates() {
        // 获取所有没有经纬度信息的站点
        List<Station> stationsWithoutCoordinates = stationRepository.findByLongitudeIsNullOrLatitudeIsNull();
        
        System.out.println("需要更新坐标的站点数量: " + stationsWithoutCoordinates.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (int i = 0; i < stationsWithoutCoordinates.size(); i++) {
            Station station = stationsWithoutCoordinates.get(i);
            String stationName = station.getStationName();
            
            if (stationName != null && !stationName.trim().isEmpty()) {
                // 尝试获取坐标，如果失败尝试不同的名称格式
                Map<String, Object> coordinates = geocodeStation(stationName);
                
                // 如果第一次尝试失败，尝试添加"站"字
                if (coordinates == null) {
                    coordinates = geocodeStation(stationName + "站");
                }
                
                // 如果仍然失败，尝试在名称前后加"火车站"
                if (coordinates == null) {
                    coordinates = geocodeStation(stationName + "火车站");
                }
                
                if (coordinates != null) {
                    // 更新站点的经纬度信息
                    station.setLongitude((Double) coordinates.get("longitude"));
                    station.setLatitude((Double) coordinates.get("latitude"));
                    stationRepository.save(station);
                    successCount++;
                    System.out.println("成功更新站点: " + stationName + ", 经度: " + coordinates.get("longitude") + ", 纬度: " + coordinates.get("latitude"));
                } else {
                    failCount++;
                    System.out.println("未能获取站点坐标: " + stationName);
                }
                
                try {
                    // 避免请求过于频繁，延迟200毫秒
                    Thread.sleep(200);
                    
                    // 每处理10个站点输出一次进度
                    if ((i + 1) % 10 == 0) {
                        System.out.println("已处理: " + (i + 1) + "/" + stationsWithoutCoordinates.size() + ", 成功: " + successCount + ", 失败: " + failCount);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("坐标更新过程被中断");
                    break;
                }
            }
        }
        
        System.out.println("坐标更新完成，总计: " + stationsWithoutCoordinates.size() + ", 成功: " + successCount + ", 失败: " + failCount);
    }
    
    @Override
    public Map<String, Object> getStationCoordinateStats() {
        // 获取所有站点数量
        long totalStations = stationRepository.count();
        
        // 获取没有经纬度信息的站点数量
        List<Station> stationsWithoutCoordinates = stationRepository.findByLongitudeIsNullOrLatitudeIsNull();
        long stationsWithoutCoordsCount = stationsWithoutCoordinates.size();
        
        // 计算有坐标信息的站点数量
        long stationsWithCoordsCount = totalStations - stationsWithoutCoordsCount;
        
        // 计算坐标信息完整率
        double completionRate = totalStations > 0 ? (double) stationsWithCoordsCount / totalStations * 100 : 0;
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStations", totalStations);
        stats.put("stationsWithCoordinates", stationsWithCoordsCount);
        stats.put("stationsWithoutCoordinates", stationsWithoutCoordsCount);
        stats.put("completionRate", completionRate);
        
        // 如果没有坐标信息的站点数量较多，返回前几个示例
        if (stationsWithoutCoordsCount > 0) {
            List<String> exampleStations = stationsWithoutCoordinates.stream()
                .limit(10)
                .map(Station::getStationName)
                .collect(Collectors.toList());
            stats.put("exampleStationsWithoutCoords", exampleStations);
        }
        
        return stats;
    }
    
    @Override
    public void calculateAndSetStationPassengerVolume() {
        // 使用存储过程或查询来计算每个站点的客流数量
        // 通过统计票务销售表中的上下客数量来计算
        List<Object[]> results = ticketSaleRepository.findStationTraffic();
        
        for (Object[] result : results) {
            Long stationId = (Long) result[0];
            Long passengerVolume = (Long) result[1];
            
            // 更新站点的客流数量
            Station station = stationRepository.findById(stationId).orElse(null);
            if (station != null) {
                station.setPassengerVolume(passengerVolume);
                stationRepository.save(station);
            }
        }
    }
}