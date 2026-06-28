package com.railway.analysis.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "trains")
public class Train {
    @Id
    @Column(name = "列车编码")
    private Long trainId;

    @Column(name = "列车代码")
    private String trainCode;

    @Column(name = "列车运量")
    private Double capacity;

    // Getters and Setters
    public Long getTrainId() {
        return trainId;
    }

    public void setTrainId(Long trainId) {
        this.trainId = trainId;
    }

    public String getTrainCode() {
        return trainCode;
    }

    public void setTrainCode(String trainCode) {
        this.trainCode = trainCode;
    }

    public Double getCapacity() {
        return capacity;
    }

    public void setCapacity(Double capacity) {
        this.capacity = capacity;
    }
}