package com.graphhopper.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RamerDouglasPeuckerLtsTest {

    @Test
    public void testSimplifyPreservesLts() {
        PointList points = new PointList(5, false);
        points.addWithLTS(0, 0, 1);
        points.addWithLTS(0.00001, 0.00001, 3);
        points.addWithLTS(0.00002, 0.00002, 3);
        points.addWithLTS(1, 1, 2);

        new RamerDouglasPeucker().setMaxDistance(100).simplify(points);

        assertEquals(2, points.size());
        assertEquals(1, (int) points.getLTS(0));
        assertEquals(2, (int) points.getLTS(1));
    }
}
