package com.railway.analysis.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "railway_lines")
public class Line {
    @Id
    @Column(name = "运营线路编码")
    private Long lineId;

    @Column(name = "运营线路名称")
    private String lineName;

    @Column(name = "运营线路里程")
    private Double lineMileage;

    // Getters and Setters
    public Long getLineId() {
        return lineId;
    }

    public void setLineId(Long lineId) {
        this.lineId = lineId;
    }

    public String getLineName() {
        return lineName;
    }

    public void setLineName(String lineName) {
        this.lineName = lineName;
    }

    public Double getLineMileage() {
        return lineMileage;
    }

    public void setLineMileage(Double lineMileage) {
        this.lineMileage = lineMileage;
    }
}