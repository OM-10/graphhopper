package com.graphhopper.jackson;

import com.fasterxml.jackson.databind.JsonNode;
import com.graphhopper.GHResponse;
import com.graphhopper.ResponsePath;
import com.graphhopper.util.PointList;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ResponsePathLtsSerializationTest {

    @Test
    public void testFetchLtsLevelsAndSerialize() {
        PointList points = new PointList(4, false);
        points.addWithLTS(35.0, -111.0, 1);
        points.addWithLTS(35.1, -111.1, 2);
        points.addWithLTS(35.2, -111.2, 4);

        assertArrayEquals(new int[]{1, 2, 4}, ResponsePathSerializer.fetchLTSLevels(points));

        ResponsePath path = new ResponsePath();
        path.setPoints(points);
        path.setDistance(100);
        path.setRouteWeight(10);
        path.setTime(1000);

        GHResponse ghRsp = new GHResponse();
        ghRsp.add(path);

        JsonNode json = ResponsePathSerializer.jsonObject(
                ghRsp,
                new ResponsePathSerializer.Info(List.of("GraphHopper"), 1, null),
                false, true, false, false, 1e5);

        JsonNode lts = json.get("paths").get(0).get("lts");
        assertEquals(3, lts.size());
        assertEquals(1, lts.get(0).asInt());
        assertEquals(2, lts.get(1).asInt());
        assertEquals(4, lts.get(2).asInt());
    }
}
