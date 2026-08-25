package com.graphhopper.util;

/**
 * Angle thresholds for classifying turn direction. Defaults match avoid_turns.json.
 */
public class TurnCostConfig {
    private double minRightAngle = -25;
    private double maxRightAngle = -80;
    private double minLeftAngle = 25;
    private double maxLeftAngle = 80;

    public TurnCostConfig() {
    }

    public double getMinRightAngle() {
        return minRightAngle;
    }

    public TurnCostConfig setMinRightAngle(double minRightAngle) {
        this.minRightAngle = minRightAngle;
        return this;
    }

    public double getMaxRightAngle() {
        return maxRightAngle;
    }

    public TurnCostConfig setMaxRightAngle(double maxRightAngle) {
        this.maxRightAngle = maxRightAngle;
        return this;
    }

    public double getMinLeftAngle() {
        return minLeftAngle;
    }

    public TurnCostConfig setMinLeftAngle(double minLeftAngle) {
        this.minLeftAngle = minLeftAngle;
        return this;
    }

    public double getMaxLeftAngle() {
        return maxLeftAngle;
    }

    public TurnCostConfig setMaxLeftAngle(double maxLeftAngle) {
        this.maxLeftAngle = maxLeftAngle;
        return this;
    }
}
