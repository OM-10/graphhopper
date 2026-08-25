package com.graphhopper.routing.util;

import com.graphhopper.reader.ReaderWay;
import com.graphhopper.routing.ev.*;
import com.graphhopper.routing.util.parsers.OrientationCalculator;
import com.graphhopper.storage.BaseGraph;
import com.graphhopper.storage.JunctionNodeDetails;
import com.graphhopper.util.EdgeIteratorState;
import com.graphhopper.util.FetchMode;
import com.graphhopper.util.PointList;
import com.graphhopper.util.TurnCostConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DirectionHandlerTest {

    @AfterEach
    public void tearDown() {
        JunctionNodeDetails.INSTANCE.clear();
    }

    @Test
    public void testLeftTurnHighAadtAtTrafficSignals() {
        EncodingManager em = createEncodingManager();
        BaseGraph graph = createGraphWithTurn(em);
        JunctionNodeDetails.INSTANCE.put(1, RoadJunction.TRAFFIC_SIGNALS);

        DirectionHandler handler = DirectionHandler.DIRECTION_HANDLER;
        EdgeIteratorState in = graph.getEdgeIteratorState(0, 1);
        EdgeIteratorState out = graph.getEdgeIteratorState(1, 1);
        double penalty = handler.getTurnCostBasedOnDirection(graph, em,
                in.getEdge(), 1, out.getEdge(), 0, new TurnCostConfig());

        assertEquals(AversionCode.REACH_DESTINATION.getValue(), penalty, 0.01);
    }

    @Test
    public void testAadtPenaltyMappingAddsToBasePenalty() {
        EncodingManager em = createEncodingManager();
        BaseGraph graph = createGraphWithTurn(em);
        JunctionNodeDetails.INSTANCE.put(1, RoadJunction.STOP);

        AadtJunctionTurnPenaltyMapping mapping = new AadtJunctionTurnPenaltyMapping(
                graph, em, new TurnCostConfig(), (g, eia, in, via, out) -> 2);

        EdgeIteratorState in = graph.getEdgeIteratorState(0, 1);
        EdgeIteratorState out = graph.getEdgeIteratorState(1, 1);
        double penalty = mapping.get(graph, graph.getEdgeAccess(), in.getEdge(), 1, out.getEdge());

        assertTrue(penalty >= 2);
    }

    private EncodingManager createEncodingManager() {
        return EncodingManager.start()
                .add(VehicleAccess.create("bike"))
                .add(VehicleSpeed.create("bike", 5, 5, true))
                .add(Orientation.create())
                .add(AadtVolume.create())
                .build();
    }

    private BaseGraph createGraphWithTurn(EncodingManager em) {
        BaseGraph graph = new BaseGraph.Builder(em).withTurnCosts(true).create();
        DecimalEncodedValue orientationEnc = em.getDecimalEncodedValue(Orientation.KEY);
        DecimalEncodedValue aadtEnc = em.getDecimalEncodedValue(AadtVolume.KEY);
        BooleanEncodedValue accessEnc = em.getBooleanEncodedValue(VehicleAccess.key("bike"));
        DecimalEncodedValue speedEnc = em.getDecimalEncodedValue(VehicleSpeed.key("bike"));
        OrientationCalculator orientationCalculator = new OrientationCalculator(orientationEnc);

        EdgeIteratorState edge0 = graph.edge(0, 1).setDistance(100).set(accessEnc, true, true).set(speedEnc, 20, 20);
        EdgeIteratorState edge1 = graph.edge(1, 2).setDistance(100).set(accessEnc, true, true).set(speedEnc, 20, 20).set(aadtEnc, 17000, 17000);

        edge0.setWayGeometry(createLine(51.0, 13.0, 51.0, 13.01));
        edge1.setWayGeometry(createLine(51.0, 13.01, 51.01, 13.01));

        ReaderWay way0 = new ReaderWay(1);
        way0.setTag("point_list", edge0.fetchWayGeometry(FetchMode.ALL));
        orientationCalculator.handleWayTags(edge0.getEdge(), graph.getEdgeAccess(), way0, null);

        ReaderWay way1 = new ReaderWay(2);
        way1.setTag("point_list", edge1.fetchWayGeometry(FetchMode.ALL));
        orientationCalculator.handleWayTags(edge1.getEdge(), graph.getEdgeAccess(), way1, null);

        return graph;
    }

    private PointList createLine(double lat1, double lon1, double lat2, double lon2) {
        PointList list = new PointList(2, false);
        list.add(lat1, lon1);
        list.add(lat2, lon2);
        return list;
    }
}
