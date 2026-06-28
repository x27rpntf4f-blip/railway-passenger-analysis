package com.railway.analysis.repository;

import com.railway.analysis.entity.Line;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LineRepository extends JpaRepository<Line, Long> {
    List<Line> findByLineNameContaining(String name);

    @Query("SELECT l FROM Line l WHERE l.lineId IN :lineIds")
    List<Line> findByIds(@Param("lineIds") List<Long> lineIds);

    @Query(value = "SELECT * FROM railway_lines WHERE " +
           "(:name IS NULL OR `运营线路名称` LIKE CONCAT('%',:name,'%')) AND " +
           "(:lineId IS NULL OR `运营线路编码` = :lineId)",
           nativeQuery = true)
    List<Line> findAdvanced(@Param("name") String name, @Param("lineId") Long lineId);
}