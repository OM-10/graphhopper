package com.graphhopper.resources;

import com.fasterxml.jackson.databind.JsonNode;

public class Document {
    private String fromGeoId;
    private String toGeoId;
    private String totalDistance;
    private String totalTime;
    private String lts1Distance;
    private String lts2Distance;
    private String lts3Distance;
    private String lts4Distance;

    private String lts1Percentage;
    private String lts2Percentage;
    private String lts3Percentage;
    private String lts4Percentage;

    public String getFromGeoId() {
        return fromGeoId;
    }

    public void setFromGeoId(String fromGeoId) {
        this.fromGeoId = fromGeoId;
    }

    public String getToGeoId() {
        return toGeoId;
    }

    public void setToGeoId(String toGeoId) {
        this.toGeoId = toGeoId;
    }

    public String getTotalDistance() {
        return totalDistance;
    }

    public void setTotalDistance(String totalDistance) {
        this.totalDistance = totalDistance;
    }

    public String getTotalTime() {
        return totalTime;
    }

    public void setTotalTime(String totalTime) {
        this.totalTime = totalTime;
    }

    public String getLts1Distance() {
        return lts1Distance;
    }

    public void setLts1Distance(String lts1Distance) {
        this.lts1Distance = lts1Distance;
    }

    public String getLts2Distance() {
        return lts2Distance;
    }

    public void setLts2Distance(String lts2Distance) {
        this.lts2Distance = lts2Distance;
    }

    public String getLts3Distance() {
        return lts3Distance;
    }

    public void setLts3Distance(String lts3Distance) {
        this.lts3Distance = lts3Distance;
    }

    public String getLts4Distance() {
        return lts4Distance;
    }

    public void setLts4Distance(String lts4Distance) {
        this.lts4Distance = lts4Distance;
    }

    public String getLts1Percentage() {
        return lts1Percentage;
    }

    public void setLts1Percentage(String lts1Percentage) {
        this.lts1Percentage = lts1Percentage;
    }

    public String getLts2Percentage() {
        return lts2Percentage;
    }

    public void setLts2Percentage(String lts2Percentage) {
        this.lts2Percentage = lts2Percentage;
    }

    public String getLts3Percentage() {
        return lts3Percentage;
    }

    public void setLts3Percentage(String lts3Percentage) {
        this.lts3Percentage = lts3Percentage;
    }

    public String getLts4Percentage() {
        return lts4Percentage;
    }

    public void setLts4Percentage(String lts4Percentage) {
        this.lts4Percentage = lts4Percentage;
    }
}
