package com.railway.analysis.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "line_stations")
public class LineStation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "运营线路编码")
    private Long lineId;                                                  

    @Column(name = "站点id")
    private Long stationId;

    @Column(name = "线路站点id")
    private Long lineStationId;

    @Column(name = "运营线路站间距离")
    private Double distance;

    @Column(name = "是否要停靠")
    private Double stopFlag;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getLineId() {
        return lineId;
    }

    public void setLineId(Long lineId) {
        this.lineId = lineId;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public Long getLineStationId() {
        return lineStationId;
    }

    public void setLineStationId(Long lineStationId) {
        this.lineStationId = lineStationId;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Double getStopFlag() {
        return stopFlag;
    }

    public void setStopFlag(Double stopFlag) {
        this.stopFlag = stopFlag;
    }
}