package com.railway.analysis.repository;

import com.railway.analysis.entity.TicketSale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface TicketSaleRepository extends JpaRepository<TicketSale, Long> {
    List<TicketSale> findByStationId(Long stationId);
    
    Page<TicketSale> findByStationId(Long stationId, Pageable pageable);
    
    Page<TicketSale> findByTrainId(Long trainId, Pageable pageable);
    
    Page<TicketSale> findByLineId(Long lineId, Pageable pageable);
    
    List<TicketSale> findByTrainId(Long trainId);
    
    List<TicketSale> findByOperationDate(String operationDate);
    
    @Query("SELECT t FROM TicketSale t WHERE t.operationDate BETWEEN :startDate AND :endDate")
    List<TicketSale> findByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query("SELECT SUM(t.revenue) FROM TicketSale t WHERE t.operationDate BETWEEN :startDate AND :endDate")
    Double findRevenueByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query("SELECT COUNT(t) FROM TicketSale t WHERE t.operationDate BETWEEN :startDate AND :endDate")
    Long findTicketCountByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query("SELECT t.stationId, COUNT(t) FROM TicketSale t WHERE t.operationDate BETWEEN :startDate AND :endDate GROUP BY t.stationId ORDER BY COUNT(t) DESC")
    List<Object[]> findStationTrafficByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query("SELECT t.lineId, COUNT(t) FROM TicketSale t WHERE t.operationDate BETWEEN :startDate AND :endDate GROUP BY t.lineId ORDER BY COUNT(t) DESC")
    List<Object[]> findLineTrafficByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query("SELECT t.trainId, COUNT(t) FROM TicketSale t WHERE t.operationDate BETWEEN :startDate AND :endDate GROUP BY t.trainId ORDER BY COUNT(t) DESC")
    List<Object[]> findTrainTrafficByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query(value = "SELECT * FROM ticket_sales WHERE " +
           "(:stationId IS NULL OR `站点id` = :stationId) AND " +
           "(:trainId IS NULL OR `列车编码` = :trainId) AND " +
           "(:operationDate IS NULL OR `运行日期` = :operationDate) AND " +
           "(:lineId IS NULL OR `运营线路编码` = :lineId) AND " +
           "(:boardingCount IS NULL OR `上客量` = :boardingCount) AND " +
           "(:revenue IS NULL OR `收入` = :revenue)",
           nativeQuery = true)
    List<TicketSale> findAdvanced(@Param("stationId") Long stationId, @Param("trainId") Long trainId, 
                                 @Param("operationDate") String operationDate, @Param("lineId") Long lineId,
                                 @Param("boardingCount") Double boardingCount, @Param("revenue") Double revenue);
    
    @Query(value = "SELECT * FROM ticket_sales WHERE " +
           "(:stationId IS NULL OR `站点id` = :stationId) AND " +
           "(:trainId IS NULL OR `列车编码` = :trainId) AND " +
           "(:operationDate IS NULL OR `运行日期` = :operationDate) AND " +
           "(:lineId IS NULL OR `运营线路编码` = :lineId) AND " +
           "(:boardingCount IS NULL OR `上客量` = :boardingCount) AND " +
           "(:revenue IS NULL OR `收入` = :revenue)",
           countQuery = "SELECT COUNT(*) FROM ticket_sales WHERE " +
           "(:stationId IS NULL OR `站点id` = :stationId) AND " +
           "(:trainId IS NULL OR `列车编码` = :trainId) AND " +
           "(:operationDate IS NULL OR `运行日期` = :operationDate) AND " +
           "(:lineId IS NULL OR `运营线路编码` = :lineId) AND " +
           "(:boardingCount IS NULL OR `上客量` = :boardingCount) AND " +
           "(:revenue IS NULL OR `收入` = :revenue)",
           nativeQuery = true)
    Page<TicketSale> findByMultipleCriteriaWithPagination(@Param("stationId") Long stationId, @Param("trainId") Long trainId, 
                                 @Param("operationDate") String operationDate, @Param("lineId") Long lineId,
                                 @Param("boardingCount") Double boardingCount, @Param("revenue") Double revenue, Pageable pageable);
    
    @Query(value = "SELECT `站点id`, SUM(`上客量`), SUM(`下客量`) FROM ticket_sales WHERE `运行日期` = :date GROUP BY `站点id` ORDER BY (SUM(`上客量`) + SUM(`下客量`)) DESC", nativeQuery = true)
    List<Object[]> findStationBoardingAlightingTrafficByDate(@Param("date") String date);
    
    @Query(value = "SELECT `运营线路编码`, SUM(`上客量`), SUM(`下客量`) FROM ticket_sales WHERE `运营线路编码` = :lineId AND `运行日期` = :date GROUP BY `运营线路编码`", nativeQuery = true)
    List<Object[]> findLineBoardingAlightingTrafficByDateForLine(@Param("date") String date, @Param("lineId") Long lineId);
    
    @Query(value = "SELECT `运营线路编码`, SUM(`上客量`), SUM(`下客量`) FROM ticket_sales WHERE `运营线路编码` = :lineId AND `运行日期` BETWEEN :startDate AND :endDate GROUP BY `运营线路编码`", nativeQuery = true)
    List<Object[]> findLineBoardingAlightingTrafficByDateRangeForLine(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("lineId") Long lineId);
    
    @Query(value = "SELECT SUM(`收入`) FROM ticket_sales WHERE `运营线路编码` = :lineId AND `运行日期` BETWEEN :startDate AND :endDate", nativeQuery = true)
    Double findRevenueByDateRangeAndLineId(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("lineId") Long lineId);
    
    @Query(value = "SELECT `站点id`, SUM(`上客量`), SUM(`下客量`) FROM ticket_sales WHERE `运行日期` BETWEEN :startDate AND :endDate GROUP BY `站点id` ORDER BY (SUM(`上客量`) + SUM(`下客量`)) DESC", nativeQuery = true)
    List<Object[]> findStationBoardingAlightingTrafficByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query(value = "SELECT `站点id`, SUM(`上客量`), SUM(`下客量`) FROM ticket_sales WHERE `运营线路编码` = :lineId AND `运行日期` BETWEEN :startDate AND :endDate GROUP BY `站点id` ORDER BY (SUM(`上客量`) + SUM(`下客量`)) DESC", nativeQuery = true)
    List<Object[]> findStationBoardingAlightingTrafficByDateRangeForLine(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("lineId") Long lineId);
    
    @Query(value = "SELECT `列车编码`, SUM(`上客量`), SUM(`下客量`) FROM ticket_sales WHERE `运行日期` = :date GROUP BY `列车编码` ORDER BY (SUM(`上客量`) + SUM(`下客量`)) DESC", nativeQuery = true)
    List<Object[]> findTrainBoardingAlightingTrafficByDate(@Param("date") String date);
    
    @Query(value = "SELECT `运营线路编码`, SUM(`上客量`), SUM(`下客量`) FROM ticket_sales WHERE `运行日期` = :date GROUP BY `运营线路编码` ORDER BY (SUM(`上客量`) + SUM(`下客量`)) DESC", nativeQuery = true)
    List<Object[]> findLineBoardingAlightingTrafficByDate(@Param("date") String date);
    
    @Query(value = "SELECT `运营线路编码`, SUM(`上客量`), SUM(`下客量`) FROM ticket_sales WHERE `运行日期` BETWEEN :startDate AND :endDate GROUP BY `运营线路编码` ORDER BY (SUM(`上客量`) + SUM(`下客量`)) DESC", nativeQuery = true)
    List<Object[]> findLineBoardingAlightingTrafficByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query(value = "SELECT `列车编码`, SUM(`上客量`), SUM(`下客量`) FROM ticket_sales WHERE `运行日期` BETWEEN :startDate AND :endDate GROUP BY `列车编码` ORDER BY (SUM(`上客量`) + SUM(`下客量`)) DESC", nativeQuery = true)
    List<Object[]> findTrainBoardingAlightingTrafficByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query(value = "SELECT t.`列车编码`, t.`列车代码`, SUM(ts.`上客量`), SUM(ts.`下客量`) FROM trains t INNER JOIN ticket_sales ts ON t.`列车编码` = ts.`列车编码` WHERE ts.`运行日期` BETWEEN :startDate AND :endDate GROUP BY t.`列车编码`, t.`列车代码` ORDER BY (SUM(ts.`上客量`) + SUM(ts.`下客量`)) DESC", nativeQuery = true)
    List<Object[]> findTrainTrafficWithCodeByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query(value = "SELECT t.`列车编码`, t.`列车代码`, SUM(ts.`上客量`), SUM(ts.`下客量`) FROM trains t INNER JOIN ticket_sales ts ON t.`列车编码` = ts.`列车编码` WHERE ts.`运行日期` BETWEEN :startDate AND :endDate GROUP BY t.`列车编码`, t.`列车代码`", nativeQuery = true)
    List<Object[]> findAllTrainTrafficWithCodeByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query(value = "SELECT `站点id`, CAST((SUM(`上客量`) + SUM(`下客量`)) AS SIGNED) AS total_traffic FROM ticket_sales GROUP BY `站点id` ORDER BY total_traffic DESC", nativeQuery = true)
    List<Object[]> findStationTraffic();
    
    @Query(value = "SELECT DISTINCT `运营线路编码` FROM ticket_sales ORDER BY `运营线路编码`", nativeQuery = true)
    List<Object[]> findAllLineIds();
    
    @Query(value = "SELECT DISTINCT `运营线路编码` FROM ticket_sales WHERE `运行日期` = :date ORDER BY `运营线路编码`", nativeQuery = true)
    List<Long> findLineIdsByDate(@Param("date") String date);
    
    @Query(value = "SELECT `起点站电报码`, `终到站电报码`, COUNT(*) FROM ticket_sales WHERE `运行日期` BETWEEN :startDate AND :endDate GROUP BY `起点站电报码`, `终到站电报码` ORDER BY COUNT(*) DESC", nativeQuery = true)
    List<Object[]> findOriginDestinationTraffic(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query(value = "SELECT * FROM trains WHERE `列车编码` = :trainId", nativeQuery = true)
    List<Object[]> findTrainById(@Param("trainId") Long trainId);
    
    @Query(value = "SELECT COUNT(*) FROM ticket_sales WHERE `列车编码` = :trainId", nativeQuery = true)
    List<Object[]> countTicketsByTrainId(@Param("trainId") Long trainId);
    
    @Query(value = "SELECT DISTINCT `列车编码` FROM ticket_sales ORDER BY `列车编码` LIMIT 20", nativeQuery = true)
    List<Object[]> findAllTrainIds();
    
    @Query(value = "SELECT `到达时间`, CAST(`上客量` AS SIGNED), CAST(`下客量` AS SIGNED) FROM ticket_sales WHERE `运行日期` = :date AND `到达时间` IS NOT NULL GROUP BY `到达时间`, `上客量`, `下客量` UNION ALL SELECT `出发时间`, CAST(`上客量` AS SIGNED), CAST(`下客量` AS SIGNED) FROM ticket_sales WHERE `运行日期` = :date AND `出发时间` IS NOT NULL GROUP BY `出发时间`, `上客量`, `下客量` UNION ALL SELECT `售票时间`, CAST(`上客量` AS SIGNED), CAST(`下客量` AS SIGNED) FROM ticket_sales WHERE `运行日期` = :date AND `售票时间` IS NOT NULL GROUP BY `售票时间`, `上客量`, `下客量`", nativeQuery = true)
    List<Object[]> findHourlyPassengerTrafficByDate(@Param("date") String date);
    
    @Query(value = "SELECT `到达时间`, CAST(`上客量` AS SIGNED), CAST(`下客量` AS SIGNED) FROM ticket_sales WHERE `运行日期` BETWEEN :startDate AND :endDate AND `到达时间` IS NOT NULL GROUP BY `到达时间`, `上客量`, `下客量` UNION ALL SELECT `出发时间`, CAST(`上客量` AS SIGNED), CAST(`下客量` AS SIGNED) FROM ticket_sales WHERE `运行日期` BETWEEN :startDate AND :endDate AND `出发时间` IS NOT NULL GROUP BY `出发时间`, `上客量`, `下客量` UNION ALL SELECT `售票时间`, CAST(`上客量` AS SIGNED), CAST(`下客量` AS SIGNED) FROM ticket_sales WHERE `运行日期` BETWEEN :startDate AND :endDate AND `售票时间` IS NOT NULL GROUP BY `售票时间`, `上客量`, `下客量`", nativeQuery = true)
    List<Object[]> findHourlyPassengerTrafficByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query(value = "SELECT `售票站`, `到达站`, COUNT(*) FROM ticket_sales WHERE `运行日期` BETWEEN :startDate AND :endDate GROUP BY `售票站`, `到达站` ORDER BY COUNT(*) DESC", nativeQuery = true)
    List<Object[]> findTicketSalesOriginDestination(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query(value = "SELECT `运行日期`, SUM(`上客量`), SUM(`下客量`) FROM ticket_sales WHERE `运行日期` BETWEEN :startDate AND :endDate GROUP BY `运行日期` ORDER BY `运行日期`", nativeQuery = true)
    List<Object[]> findDailyPassengerTraffic(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    // 查询站点详细流量分析 - 起点站、终点站、售票站、到达站、最远到达站
    @Query(value = "SELECT s.`站点id`, 'origin' as station_type, COUNT(ts.`序号`) as count FROM stations s LEFT JOIN ticket_sales ts ON s.`站点电报码` = ts.`起点站电报码` WHERE ts.`运行日期` BETWEEN :startDate AND :endDate GROUP BY s.`站点id`, station_type UNION ALL SELECT s.`站点id`, 'destination' as station_type, COUNT(ts.`序号`) as count FROM stations s LEFT JOIN ticket_sales ts ON s.`站点电报码` = ts.`终到站电报码` WHERE ts.`运行日期` BETWEEN :startDate AND :endDate GROUP BY s.`站点id`, station_type UNION ALL SELECT s.`站点id`, 'boarding' as station_type, COUNT(ts.`序号`) as count FROM stations s LEFT JOIN ticket_sales ts ON s.`站点电报码` = ts.`售票站` WHERE ts.`运行日期` BETWEEN :startDate AND :endDate GROUP BY s.`站点id`, station_type UNION ALL SELECT s.`站点id`, 'arrival' as station_type, COUNT(ts.`序号`) as count FROM stations s LEFT JOIN ticket_sales ts ON s.`站点电报码` = ts.`到达站` WHERE ts.`运行日期` BETWEEN :startDate AND :endDate GROUP BY s.`站点id`, station_type UNION ALL SELECT s.`站点id`, 'final_destination' as station_type, COUNT(ts.`序号`) as count FROM stations s LEFT JOIN ticket_sales ts ON s.`站点电报码` = ts.`最远到达站` WHERE ts.`运行日期` BETWEEN :startDate AND :endDate GROUP BY s.`站点id`, station_type", nativeQuery = true)
    List<Object[]> findDetailedStationTrafficByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Query(value = "SELECT `到达时间`, CAST(`上客量` AS SIGNED), CAST(`下客量` AS SIGNED) FROM ticket_sales WHERE `运行日期` = :date AND `运营线路编码` = :lineId AND `到达时间` IS NOT NULL GROUP BY `到达时间`, `上客量`, `下客量` UNION ALL SELECT `出发时间`, CAST(`上客量` AS SIGNED), CAST(`下客量` AS SIGNED) FROM ticket_sales WHERE `运行日期` = :date AND `运营线路编码` = :lineId AND `出发时间` IS NOT NULL GROUP BY `出发时间`, `上客量`, `下客量` UNION ALL SELECT `售票时间`, CAST(`上客量` AS SIGNED), CAST(`下客量` AS SIGNED) FROM ticket_sales WHERE `运行日期` = :date AND `运营线路编码` = :lineId AND `售票时间` IS NOT NULL GROUP BY `售票时间`, `上客量`, `下客量`", nativeQuery = true)
    List<Object[]> findHourlyPassengerTrafficByDateAndLine(@Param("date") String date, @Param("lineId") Long lineId);
    
    @Query(value = "SELECT `座位类型编码`, COUNT(*) FROM ticket_sales WHERE `运行日期` = :date GROUP BY `座位类型编码` ORDER BY COUNT(*) DESC", nativeQuery = true)
    List<Object[]> findSeatTypeDistributionByDate(@Param("date") String date);
    
    @Query(value = "SELECT `座位类型编码`, COUNT(*) FROM ticket_sales WHERE `运行日期` = :date AND `运营线路编码` = :lineId GROUP BY `座位类型编码` ORDER BY COUNT(*) DESC", nativeQuery = true)
    List<Object[]> findSeatTypeDistributionByDateAndLine(@Param("date") String date, @Param("lineId") Long lineId);
    
    List<TicketSale> findByLineIdAndOperationDate(Long lineId, String operationDate);
}