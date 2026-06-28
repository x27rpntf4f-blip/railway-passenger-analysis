package com.railway.analysis.repository;

import com.railway.analysis.entity.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface StationRepository extends JpaRepository<Station, Long> {
    List<Station> findByStationNameContaining(String name);
    
    Station findByStationTelecode(String telecode);
    
    @Query(value = "SELECT * FROM stations WHERE " +
           "(:name IS NULL OR `站点名称` LIKE CONCAT('%',:name,'%')) AND " +
           "(:code IS NULL OR `站点code` = :code) AND " +
           "(:telecode IS NULL OR `站点电报码` LIKE CONCAT('%',:telecode,'%'))",
           nativeQuery = true)
    List<Station> findAdvanced(@Param("name") String name, @Param("code") String code, @Param("telecode") String telecode);
    
    @Query(value = "SELECT * FROM stations WHERE " +
           "(:name IS NULL OR `站点名称` LIKE CONCAT('%',:name,'%')) AND " +
           "(:code IS NULL OR `站点code` = :code) AND " +
           "(:telecode IS NULL OR `站点电报码` LIKE CONCAT('%',:telecode,'%'))",
           countQuery = "SELECT COUNT(*) FROM stations WHERE " +
           "(:name IS NULL OR `站点名称` LIKE CONCAT('%',:name,'%')) AND " +
           "(:code IS NULL OR `站点code` = :code) AND " +
           "(:telecode IS NULL OR `站点电报码` LIKE CONCAT('%',:telecode,'%'))",
           nativeQuery = true)
    Page<Station> findAdvancedWithPagination(@Param("name") String name, @Param("code") String code, @Param("telecode") String telecode, Pageable pageable);
    
    @Query("SELECT s FROM Station s WHERE s.stationId IN :stationIds")
    List<Station> findByIds(@Param("stationIds") List<Long> stationIds);
    
    @Query("SELECT s FROM Station s WHERE s.longitude IS NULL OR s.latitude IS NULL")
    List<Station> findByLongitudeIsNullOrLatitudeIsNull();
}