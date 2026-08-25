package com.graphhopper.routing.util;

import com.graphhopper.routing.ev.AadtVolume;
import com.graphhopper.routing.ev.DecimalEncodedValue;
import com.graphhopper.routing.ev.Orientation;
import com.graphhopper.routing.ev.RoadJunction;
import com.graphhopper.routing.util.EncodingManager;
import com.graphhopper.routing.weighting.custom.CustomWeighting;
import com.graphhopper.routing.weighting.custom.CustomWeightingHelper;
import com.graphhopper.storage.BaseGraph;
import com.graphhopper.storage.JunctionNodeDetails;
import com.graphhopper.util.EdgeIteratorState;
import com.graphhopper.util.TurnCostConfig;

public class AadtJunctionTurnPenaltyMapping implements CustomWeighting.TurnPenaltyMapping {
    private final BaseGraph graph;
    private final DecimalEncodedValue orientationEnc;
    private final DecimalEncodedValue aadtVolumeEnc;
    private final TurnCostConfig turnCostConfig;
    private final CustomWeighting.TurnPenaltyMapping delegate;

    public AadtJunctionTurnPenaltyMapping(BaseGraph graph, EncodingManager encodingManager,
                                          TurnCostConfig turnCostConfig,
                                          CustomWeighting.TurnPenaltyMapping delegate) {
        this.graph = graph;
        this.turnCostConfig = turnCostConfig != null ? turnCostConfig : new TurnCostConfig();
        this.delegate = delegate;
        this.orientationEnc = encodingManager.hasEncodedValue(Orientation.KEY)
                ? encodingManager.getDecimalEncodedValue(Orientation.KEY) : null;
        this.aadtVolumeEnc = encodingManager.hasEncodedValue(AadtVolume.KEY)
                ? encodingManager.getDecimalEncodedValue(AadtVolume.KEY) : null;
    }

    @Override
    public double get(BaseGraph g, com.graphhopper.routing.ev.EdgeIntAccess edgeIntAccess,
                      int inEdge, int viaNode, int outEdge) {
        double basePenalty = delegate != null ? delegate.get(g, edgeIntAccess, inEdge, viaNode, outEdge) : 0;
        if (orientationEnc == null || aadtVolumeEnc == null)
            return basePenalty;

        RoadJunction junction = JunctionNodeDetails.INSTANCE.get(viaNode);
        if (junction == null)
            return basePenalty;

        boolean inEdgeReverse = !graph.isAdjNode(inEdge, viaNode);
        boolean outEdgeReverse = graph.isAdjNode(outEdge, viaNode);
        double changeAngle = CustomWeightingHelper.calcChangeAngle(edgeIntAccess, orientationEnc,
                inEdge, inEdgeReverse, outEdge, !outEdgeReverse);

        int direction = DirectionHandler.classifyDirection(changeAngle);
        if (direction == Integer.MIN_VALUE)
            return Double.POSITIVE_INFINITY;

        EdgeIteratorState out = graph.getEdgeIteratorState(outEdge, viaNode);
        if (out == null)
            return basePenalty;

        double aadtVolume = out.get(aadtVolumeEnc);
        Double aadtPenalty = DirectionHandler.getAadtPenalty(junction, aadtVolume, direction);
        if (aadtPenalty == null)
            return basePenalty;
        return aadtPenalty + basePenalty;
    }
}
