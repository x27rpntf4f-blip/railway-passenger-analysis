package com.railway.analysis.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stations")
public class Station {
    @Id
    @Column(name = "站点id")
    private Long stationId;

    @Column(name = "站点名称")
    private String stationName;

    @Column(name = "站点code")
    private Double stationCode;

    @Column(name = "站点电报码")
    private String stationTelecode;

    @Column(name = "简称")
    private String abbreviation;

    @Column(name = "经度")
    private Double longitude;

    @Column(name = "纬度")
    private Double latitude;

    @Column(name = "客流数量")
    private Long passengerVolume;

    // Getters and Setters
    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public Double getStationCode() {
        return stationCode;
    }

    public void setStationCode(Double stationCode) {
        this.stationCode = stationCode;
    }

    public String getStationTelecode() {
        return stationTelecode;
    }

    public void setStationTelecode(String stationTelecode) {
        this.stationTelecode = stationTelecode;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    public void setAbbreviation(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Long getPassengerVolume() {
        return passengerVolume;
    }

    public void setPassengerVolume(Long passengerVolume) {
        this.passengerVolume = passengerVolume;
    }
}