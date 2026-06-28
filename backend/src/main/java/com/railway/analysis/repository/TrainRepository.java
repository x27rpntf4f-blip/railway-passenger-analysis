package com.railway.analysis.repository;

import com.railway.analysis.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface TrainRepository extends JpaRepository<Train, Long> {
    // 默认继承了基本的CRUD操作
    
    List<Train> findByTrainCodeContaining(String code);
    
    @Query(value = "SELECT * FROM trains WHERE " +
           "(:code IS NULL OR `列车代码` LIKE CONCAT('%',:code,'%')) AND " +
           "(:capacity IS NULL OR `列车运量` = :capacity)",
           nativeQuery = true)
    List<Train> findAdvanced(@Param("code") String code, @Param("capacity") Double capacity);
    
    @Query(value = "SELECT * FROM trains WHERE " +
           "(:code IS NULL OR `列车代码` LIKE CONCAT('%',:code,'%')) AND " +
           "(:capacity IS NULL OR `列车运量` = :capacity)",
           countQuery = "SELECT COUNT(*) FROM trains WHERE " +
           "(:code IS NULL OR `列车代码` LIKE CONCAT('%',:code,'%')) AND " +
           "(:capacity IS NULL OR `列车运量` = :capacity)",
           nativeQuery = true)
    Page<Train> findAdvancedWithPagination(@Param("code") String code, @Param("capacity") Double capacity, Pageable pageable);
}