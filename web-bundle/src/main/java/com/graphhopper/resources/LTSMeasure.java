package com.graphhopper.resources;

public class LTSMeasure {

    private int time;

    private String lts1Distance;
    private String lts2Distance;
    private String lts3Distance;
    private String lts4Distance;
    private String lts1Percentage;
    private String lts2Percentage;
    private String lts3Percentage;
    private String lts4Percentage;


    public LTSMeasure(int time, String lts1Distance, String lts2Distance, String lts3Distance, String lts4Distance, String lts1Percentage, String lts2Percentage, String lts3Percentage, String lts4Percentage) {
        this.time = time;
        this.lts1Distance = lts1Distance;
        this.lts2Distance = lts2Distance;
        this.lts3Distance = lts3Distance;
        this.lts4Distance = lts4Distance;
        this.lts1Percentage = lts1Percentage;
        this.lts2Percentage = lts2Percentage;
        this.lts3Percentage = lts3Percentage;
        this.lts4Percentage = lts4Percentage;
    }

    public LTSMeasure() {
        this.time = 0;
        this.lts1Distance = "NA";
        this.lts2Distance = "NA";
        this.lts3Distance = "NA";
        this.lts4Distance = "NA";
        this.lts1Percentage = "NA";
        this.lts2Percentage = "NA";
        this.lts3Percentage = "NA";
        this.lts4Percentage = "NA";
    }


    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public String getLts1Distance() {
        return lts1Distance;
    }

    public String getLts2Distance() {
        return lts2Distance;
    }

    public String getLts3Distance() {
        return lts3Distance;
    }

    public String getLts4Distance() {
        return lts4Distance;
    }

    public String getLts1Percentage() {
        return lts1Percentage;
    }

    public String getLts2Percentage() {
        return lts2Percentage;
    }

    public String getLts3Percentage() {
        return lts3Percentage;
    }

    public String getLts4Percentage() {
        return lts4Percentage;
    }
}
