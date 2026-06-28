package com.railway.analysis.repository;

import com.railway.analysis.entity.LineStation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface LineStationRepository extends JpaRepository<LineStation, Long> {
    List<LineStation> findByLineId(Long lineId);
    
    long countByLineId(Long lineId);
    
    List<LineStation> findByStationId(Long stationId);
    
    @Query("SELECT ls FROM LineStation ls WHERE ls.lineId = :lineId AND ls.stopFlag = 1")
    List<LineStation> findStopsByLineId(@Param("lineId") Long lineId);
    
    @Query(value = "SELECT * FROM line_stations WHERE " +
           "(:lineId IS NULL OR `运营线路编码` = :lineId) AND " +
           "(:stationId IS NULL OR `站点id` = :stationId) AND " +
           "(:distance IS NULL OR `运营线路站间距离` = :distance) AND " +
           "(:stopFlag IS NULL OR `是否要停靠` = :stopFlag)",
           nativeQuery = true)
    List<LineStation> findAdvanced(@Param("lineId") Long lineId, @Param("stationId") Long stationId, 
                                  @Param("distance") Double distance, @Param("stopFlag") Integer stopFlag);
    
    @Query(value = "SELECT * FROM line_stations WHERE " +
           "(:lineId IS NULL OR `运营线路编码` = :lineId) AND " +
           "(:stationId IS NULL OR `站点id` = :stationId) AND " +
           "(:distance IS NULL OR `运营线路站间距离` = :distance) AND " +
           "(:stopFlag IS NULL OR `是否要停靠` = :stopFlag)",
           countQuery = "SELECT COUNT(*) FROM line_stations WHERE " +
           "(:lineId IS NULL OR `运营线路编码` = :lineId) AND " +
           "(:stationId IS NULL OR `站点id` = :stationId) AND " +
           "(:distance IS NULL OR `运营线路站间距离` = :distance) AND " +
           "(:stopFlag IS NULL OR `是否要停靠` = :stopFlag)",
           nativeQuery = true)
    Page<LineStation> findAdvancedWithPagination(@Param("lineId") Long lineId, @Param("stationId") Long stationId, 
                                  @Param("distance") Double distance, @Param("stopFlag") Integer stopFlag, Pageable pageable);
    
    @Query(value = "SELECT DISTINCT `运营线路编码` FROM line_stations WHERE `运营线路编码` IS NOT NULL AND `运营线路编码` != ''", nativeQuery = true)
    List<Long> findAllDistinctLineIds();
}