package com.railway.analysis.service;

import com.railway.analysis.repository.TicketSaleRepository;
import com.railway.analysis.repository.TrainRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TestService {
    
    @Autowired
    private TicketSaleRepository ticketSaleRepository;
    
    @Autowired
    private TrainRepository trainRepository;
    
    public List<Object[]> getAllLineIds() {
        System.out.println("=== 开始查询数据库中的所有线路ID ===");
        
        // 查询所有不同的线路ID
        List<Object[]> allLineIds = ticketSaleRepository.findAllLineIds();
        System.out.println("数据库中所有不同的线路ID:");
        for (Object[] result : allLineIds) {
            System.out.println("线路ID: " + result[0]);
        }
        
        System.out.println("=== 查询结束 ===");
        return allLineIds;
    }
    
    public void checkTrainData() {
        System.out.println("=== 开始检查列车数据 ===");
        
        // 检查特定列车ID 163
        System.out.println("检查列车ID 163 的数据:");
        
        Long trainId = 163L;
        
        // 检查trains表中是否存在列车ID为163的记录
        try {
            List<Object[]> trainResults = ticketSaleRepository.findTrainById(trainId);
            System.out.println("trains表中列车ID " + trainId + " 的记录数量: " + trainResults.size());
            for (Object[] result : trainResults) {
                System.out.print("记录内容: ");
                for (Object obj : result) {
                    System.out.print(obj + " ");
                }
                System.out.println();
            }
        } catch (Exception e) {
            System.out.println("查询trains表时出错: " + e.getMessage());
        }
        
        // 检查ticket_sales表中是否存在列车ID为163的记录
        try {
            List<Object[]> ticketResults = ticketSaleRepository.countTicketsByTrainId(trainId);
            if (ticketResults.size() > 0 && ticketResults.get(0).length > 0) {
                System.out.println("ticket_sales表中列车ID " + trainId + " 的记录数量: " + ticketResults.get(0)[0]);
            } else {
                System.out.println("ticket_sales表中列车ID " + trainId + " 的记录数量: 0");
            }
        } catch (Exception e) {
            System.out.println("查询ticket_sales表时出错: " + e.getMessage());
        }
        
        // 检查ticket_sales表中所有不同的列车编码
        try {
            List<Object[]> allTrainIds = ticketSaleRepository.findAllTrainIds();
            System.out.println("ticket_sales表中前20个不同的列车编码:");
            for (Object[] result : allTrainIds) {
                System.out.println("列车编码: " + result[0]);
            }
        } catch (Exception e) {
            System.out.println("查询ticket_sales表中所有列车编码时出错: " + e.getMessage());
        }
        
        System.out.println("=== 检查结束 ===");
    }
}