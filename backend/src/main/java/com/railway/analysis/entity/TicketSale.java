package com.railway.analysis.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ticket_sales")
public class TicketSale {
    @Id
    @Column(name = "序号")
    private Long id;

    @Column(name = "运营线路编码")
    private Long lineId;

    @Column(name = "列车编码")
    private Long trainId;

    @Column(name = "站点id")
    private Long stationId;

    @Column(name = "运行日期")
    private String operationDate;

    @Column(name = "到达时间")
    private String arrivalTime;

    @Column(name = "出发时间")
    private String departureTime;

    @Column(name = "上客量")
    private Double boardingCount;

    @Column(name = "下客量")
    private Double alightingCount;

    @Column(name = "车票类型")
    private String ticketType;

    @Column(name = "车票价格")
    private Double ticketPrice;

    @Column(name = "座位类型编码")
    private String seatTypeCode;

    @Column(name = "起点站电报码")
    private String originStationCode;

    @Column(name = "终到站电报码")
    private String destinationStationCode;

    @Column(name = "列车等级码")
    private String trainGradeCode;

    @Column(name = "列车类型码")
    private String trainTypeCode;

    @Column(name = "售票站")
    private String ticketOffice;

    @Column(name = "最远到达站")
    private String farthestDestination;

    @Column(name = "售票时间")
    private String ticketSaleTime;

    @Column(name = "到达站")
    private String arrivalStation;

    @Column(name = "收入")
    private Double revenue;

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

    public Long getTrainId() {
        return trainId;
    }

    public void setTrainId(Long trainId) {
        this.trainId = trainId;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public String getOperationDate() {
        return operationDate;
    }

    public void setOperationDate(String operationDate) {
        this.operationDate = operationDate;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(String arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }

    public Double getBoardingCount() {
        return boardingCount;
    }

    public void setBoardingCount(Double boardingCount) {
        this.boardingCount = boardingCount;
    }

    public Double getAlightingCount() {
        return alightingCount;
    }

    public void setAlightingCount(Double alightingCount) {
        this.alightingCount = alightingCount;
    }

    public String getTicketType() {
        return ticketType;
    }

    public void setTicketType(String ticketType) {
        this.ticketType = ticketType;
    }

    public Double getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(Double ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public String getSeatTypeCode() {
        return seatTypeCode;
    }

    public void setSeatTypeCode(String seatTypeCode) {
        this.seatTypeCode = seatTypeCode;
    }

    public String getOriginStationCode() {
        return originStationCode;
    }

    public void setOriginStationCode(String originStationCode) {
        this.originStationCode = originStationCode;
    }

    public String getDestinationStationCode() {
        return destinationStationCode;
    }

    public void setDestinationStationCode(String destinationStationCode) {
        this.destinationStationCode = destinationStationCode;
    }

    public String getTrainGradeCode() {
        return trainGradeCode;
    }

    public void setTrainGradeCode(String trainGradeCode) {
        this.trainGradeCode = trainGradeCode;
    }

    public String getTrainTypeCode() {
        return trainTypeCode;
    }

    public void setTrainTypeCode(String trainTypeCode) {
        this.trainTypeCode = trainTypeCode;
    }

    public String getTicketOffice() {
        return ticketOffice;
    }

    public void setTicketOffice(String ticketOffice) {
        this.ticketOffice = ticketOffice;
    }

    public String getFarthestDestination() {
        return farthestDestination;
    }

    public void setFarthestDestination(String farthestDestination) {
        this.farthestDestination = farthestDestination;
    }

    public String getTicketSaleTime() {
        return ticketSaleTime;
    }

    public void setTicketSaleTime(String ticketSaleTime) {
        this.ticketSaleTime = ticketSaleTime;
    }

    public String getArrivalStation() {
        return arrivalStation;
    }

    public void setArrivalStation(String arrivalStation) {
        this.arrivalStation = arrivalStation;
    }

    public Double getRevenue() {
        return revenue;
    }

    public void setRevenue(Double revenue) {
        this.revenue = revenue;
    }
}