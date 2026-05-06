package com.pulse.ewm.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class WarehouseTask {

    @JsonProperty("WarehouseTask")
    private String warehouseTaskId;

    @JsonProperty("WarehouseNumber")
    private String warehouseNumber;

    @JsonProperty("SourceStorageBin")
    private String sourceStorageBin;

    @JsonProperty("DestinationStorageBin")
    private String destinationStorageBin;

    @JsonProperty("distanceToBin")
    private double distanceToBin;

    @JsonProperty("urgency")
    private double urgency;

    public WarehouseTask() {
    }

    public WarehouseTask(String warehouseTaskId,
                         String warehouseNumber,
                         String sourceStorageBin,
                         String destinationStorageBin,
                         double distanceToBin,
                         double urgency) {
        this.warehouseTaskId = warehouseTaskId;
        this.warehouseNumber = warehouseNumber;
        this.sourceStorageBin = sourceStorageBin;
        this.destinationStorageBin = destinationStorageBin;
        this.distanceToBin = distanceToBin;
        this.urgency = urgency;
    }

    public String getWarehouseTaskId() {
        return warehouseTaskId;
    }

    public void setWarehouseTaskId(String warehouseTaskId) {
        this.warehouseTaskId = warehouseTaskId;
    }

    public String getWarehouseNumber() {
        return warehouseNumber;
    }

    public void setWarehouseNumber(String warehouseNumber) {
        this.warehouseNumber = warehouseNumber;
    }

    public String getSourceStorageBin() {
        return sourceStorageBin;
    }

    public void setSourceStorageBin(String sourceStorageBin) {
        this.sourceStorageBin = sourceStorageBin;
    }

    public String getDestinationStorageBin() {
        return destinationStorageBin;
    }

    public void setDestinationStorageBin(String destinationStorageBin) {
        this.destinationStorageBin = destinationStorageBin;
    }

    public double getDistanceToBin() {
        return distanceToBin;
    }

    public void setDistanceToBin(double distanceToBin) {
        this.distanceToBin = distanceToBin;
    }

    public double getUrgency() {
        return urgency;
    }

    public void setUrgency(double urgency) {
        this.urgency = urgency;
    }

    @JsonIgnore
    public double getPriorityScore() {
        double safeDistance = distanceToBin <= 0 ? 0.1 : distanceToBin;
        return (1.0d / safeDistance) * urgency;
    }

    @JsonProperty("priorityScore")
    public BigDecimal getPriorityScoreRounded() {
        return BigDecimal.valueOf(getPriorityScore()).setScale(4, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return "WarehouseTask{" +
                "warehouseTaskId='" + warehouseTaskId + '\'' +
                ", sourceStorageBin='" + sourceStorageBin + '\'' +
                ", destinationStorageBin='" + destinationStorageBin + '\'' +
                ", distanceToBin=" + distanceToBin +
                ", urgency=" + urgency +
                ", priorityScore=" + getPriorityScoreRounded() +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WarehouseTask that)) {
            return false;
        }
        return Objects.equals(warehouseTaskId, that.warehouseTaskId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(warehouseTaskId);
    }
}
