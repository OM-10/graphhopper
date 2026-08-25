package com.graphhopper.routing.util;

import com.graphhopper.routing.ev.AadtVolume;
import com.graphhopper.routing.ev.DecimalEncodedValue;
import com.graphhopper.routing.ev.Orientation;
import com.graphhopper.routing.ev.RoadJunction;
import com.graphhopper.routing.weighting.custom.CustomWeightingHelper;
import com.graphhopper.storage.BaseGraph;
import com.graphhopper.storage.JunctionNodeDetails;
import com.graphhopper.util.EdgeIteratorState;
import com.graphhopper.util.TurnCostConfig;

public class DirectionHandler {
    public static final DirectionHandler DIRECTION_HANDLER = new DirectionHandler();

    public double getTurnCostBasedOnDirection(BaseGraph graph, EncodingManager encodingManager, int inEdge, int viaNode,
                                               int outEdge, double tCost, TurnCostConfig turnCostConfig) {
        RoadJunction junction = JunctionNodeDetails.INSTANCE.get(viaNode);
        if (junction == null)
            return tCost;

        DecimalEncodedValue orientationEnc = encodingManager.hasEncodedValue(Orientation.KEY)
                ? encodingManager.getDecimalEncodedValue(Orientation.KEY) : null;
        if (orientationEnc == null)
            return tCost;

        EdgeIteratorState prevEdge = graph.getEdgeIteratorState(inEdge, viaNode);
        EdgeIteratorState edge = graph.getEdgeIteratorState(outEdge, viaNode);
        if (prevEdge == null || edge == null)
            return tCost;

        boolean inEdgeReverse = !graph.isAdjNode(inEdge, viaNode);
        boolean outEdgeReverse = graph.isAdjNode(outEdge, viaNode);
        double changeAngle = CustomWeightingHelper.calcChangeAngle(graph.getEdgeAccess(), orientationEnc,
                inEdge, inEdgeReverse, outEdge, !outEdgeReverse);

        int direction = classifyDirection(changeAngle);
        if (direction == Integer.MIN_VALUE)
            return Double.POSITIVE_INFINITY;

        DecimalEncodedValue aadtVolumeEnc = encodingManager.getDecimalEncodedValue(AadtVolume.KEY);
        if (aadtVolumeEnc == null)
            return tCost;

        double aadtVolume = edge.get(aadtVolumeEnc);
        Double penalty = getAadtPenalty(junction, aadtVolume, direction);
        return penalty != null ? penalty : tCost;
    }

    static int classifyDirection(double changeAngle) {
        if (changeAngle > -25 && changeAngle < 25)
            return 0;
        if ((changeAngle >= 25 && changeAngle < 80) || (changeAngle >= 80 && changeAngle <= 180))
            return 1;
        if ((changeAngle <= -25 && changeAngle > -80) || (changeAngle <= -80 && changeAngle >= -180))
            return -1;
        return Integer.MIN_VALUE;
    }

    public static Double getAadtPenalty(RoadJunction junction, double aadtVolume, int direction) {
        if (direction == 0 || direction == 1)
            return handleStraightAndRightTurn(junction, aadtVolume);
        if (direction == -1)
            return handleLeftTurn(junction, aadtVolume);
        return null;
    }

    private static Double handleStraightAndRightTurn(RoadJunction junction, double aadtVolume) {
        int volume = (int) aadtVolume;
        if (RoadJunction.TRAFFIC_SIGNALS.equals(junction)) {
            if (volume >= 16000)
                return (double) AversionCode.VERY_BAD.getValue();
            if (volume >= 8000)
                return (double) AversionCode.BAD.getValue();
            if (volume >= 0)
                return (double) AversionCode.AVOID_MORE.getValue();
            return (double) AversionCode.AVOID.getValue();
        } else if (RoadJunction.STOP.equals(junction)) {
            return (double) AversionCode.SLIGHT_AVOID.getValue();
        } else if (RoadJunction.UNCONTROLLED_CROSSING.equals(junction)) {
            return (double) AversionCode.UNCHANGED.getValue();
        } else if (RoadJunction.ZEBRA_CROSSING.equals(junction)) {
            return (double) AversionCode.SLIGHT_AVOID.getValue();
        }
        return null;
    }

    private static Double handleLeftTurn(RoadJunction junction, double aadtVolume) {
        int volume = (int) aadtVolume;
        if (RoadJunction.TRAFFIC_SIGNALS.equals(junction)) {
            if (volume >= 16000)
                return (double) AversionCode.REACH_DESTINATION.getValue();
            if (volume >= 8000)
                return (double) AversionCode.VERY_BAD.getValue();
            return (double) AversionCode.BAD.getValue();
        } else if (RoadJunction.STOP.equals(junction)) {
            if (volume >= 8000)
                return (double) AversionCode.AVOID_MORE.getValue();
            if (volume >= 0)
                return (double) AversionCode.AVOID.getValue();
            return (double) AversionCode.SLIGHT_AVOID.getValue();
        } else if (RoadJunction.UNCONTROLLED_CROSSING.equals(junction)) {
            return (double) AversionCode.UNCHANGED.getValue();
        } else if (RoadJunction.ZEBRA_CROSSING.equals(junction)) {
            return (double) AversionCode.SLIGHT_AVOID.getValue();
        }
        return null;
    }
}
