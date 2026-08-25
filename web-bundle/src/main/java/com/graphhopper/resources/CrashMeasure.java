package com.graphhopper.resources;

public class CrashMeasure {

    private int time;
    private CrashModel crashModel;

    public CrashMeasure() {
        this.time = 0;
        this.crashModel = new CrashModel();
    }

    public CrashMeasure(int time, CrashModel crashModel) {
        this.time = time;
        this.crashModel = crashModel;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public void setCrashModel(CrashModel crashModel) {
        this.crashModel = crashModel;
    }

    public CrashModel getCrashModel() {
        return crashModel;
    }
}
