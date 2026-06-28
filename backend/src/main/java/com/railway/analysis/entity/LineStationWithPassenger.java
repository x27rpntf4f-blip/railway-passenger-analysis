package com.railway.analysis.entity;

public class LineStationWithPassenger {
    private Long id;
    private Long lineId;
    private Long stationId;
    private Long lineStationId;
    private Double distance;
    private Double stopFlag;
    private Long passengerCount;

    // 构造函数
    public LineStationWithPassenger(Long id, Long lineId, Long stationId, Long lineStationId, Double distance, Double stopFlag, Long passengerCount) {
        this.id = id;
        this.lineId = lineId;
        this.stationId = stationId;
        this.lineStationId = lineStationId;
        this.distance = distance;
        this.stopFlag = stopFlag;
        this.passengerCount = passengerCount;
    }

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

    public Long getPassengerCount() {
        return passengerCount;
    }

    public void setPassengerCount(Long passengerCount) {
        this.passengerCount = passengerCount;
    }
}