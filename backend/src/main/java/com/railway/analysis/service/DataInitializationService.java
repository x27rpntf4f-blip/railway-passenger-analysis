package com.railway.analysis.service;

import com.railway.analysis.entity.Station;
import com.railway.analysis.entity.Train;
import com.railway.analysis.entity.LineStation;
import com.railway.analysis.entity.TicketSale;
import com.railway.analysis.repository.StationRepository;
import com.railway.analysis.repository.TrainRepository;
import com.railway.analysis.repository.LineStationRepository;
import com.railway.analysis.repository.TicketSaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;

@Service
public class DataInitializationService {

    @Autowired
    private StationRepository stationRepository;
    
    @Autowired
    private TrainRepository trainRepository;
    
    @Autowired
    private LineStationRepository lineStationRepository;
    
    @Autowired
    private TicketSaleRepository ticketSaleRepository;

    @PostConstruct
    public void initializeData() {
        // 检查是否已有数据，避免重复初始化
        if (stationRepository.count() > 0) {
            System.out.println("数据已存在，跳过初始化");
            return;
        }
        
        System.out.println("数据表为空，等待用户通过前端上传Excel文件导入数据");
    }
}