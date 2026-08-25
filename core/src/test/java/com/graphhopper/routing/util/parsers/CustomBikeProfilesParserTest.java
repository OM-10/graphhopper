package com.graphhopper.routing.util.parsers;

import com.graphhopper.reader.ReaderWay;
import com.graphhopper.routing.ev.*;
import com.graphhopper.routing.util.EncodingManager;
import com.graphhopper.routing.util.PriorityCode;
import com.graphhopper.storage.IntsRef;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CustomBikeProfilesParserTest {

    @Test
    public void testEACNactoSpeed() {
        EncodingManager em = createEncodingManager("eac");
        EACBikeAverageSpeedParser parser = new EACBikeAverageSpeedParser(em);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());
        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "primary");
        way.setTag("NACTO", "Conventional Bike Lane");
        parser.handleWayTags(0, edgeIntAccess, way);
        assertEquals(20, em.getDecimalEncodedValue(VehicleSpeed.key("eac")).getDecimal(false, 0, edgeIntAccess), 0.1);
    }

    @Test
    public void testIBCNactoSpeed() {
        EncodingManager em = createEncodingManager("ibc");
        IBCBikeAverageSpeedParser parser = new IBCBikeAverageSpeedParser(em);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());
        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "primary");
        way.setTag("NACTO", "Buffered Bike Lane");
        parser.handleWayTags(0, edgeIntAccess, way);
        assertEquals(18, em.getDecimalEncodedValue(VehicleSpeed.key("ibc")).getDecimal(false, 0, edgeIntAccess), 0.1);
    }

    @Test
    public void testIBCFallsBackWithoutNacto() {
        EncodingManager em = createEncodingManager("ibc");
        IBCBikeAverageSpeedParser parser = new IBCBikeAverageSpeedParser(em);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());
        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "primary");
        parser.handleWayTags(0, edgeIntAccess, way);
        assertEquals(14, em.getDecimalEncodedValue(VehicleSpeed.key("ibc")).getDecimal(false, 0, edgeIntAccess), 0.1);
    }

    @Test
    public void testSAFNactoSpeed() {
        EncodingManager em = createEncodingManager("saf");
        SAFBikeAverageSpeedParser parser = new SAFBikeAverageSpeedParser(em);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());
        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "primary");
        way.setTag("NACTO", "Conventional Bike Lane");
        parser.handleWayTags(0, edgeIntAccess, way);
        assertEquals(24, em.getDecimalEncodedValue(VehicleSpeed.key("saf")).getDecimal(false, 0, edgeIntAccess), 0.1);
    }

    @Test
    public void testIBCPriorityFallbackWithCyclewayLane() {
        EncodingManager em = createEncodingManager("ibc");
        IBCBikePriorityParser parser = new IBCBikePriorityParser(em);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());
        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "path");
        way.setTag("cycleway", "lane");
        parser.handleWayTags(0, edgeIntAccess, way, new IntsRef(2));
        assertEquals(1.1, em.getDecimalEncodedValue(VehiclePriority.key("ibc")).getDecimal(false, 0, edgeIntAccess), 0.01);
    }

    @Test
    public void testIBCPriorityNactoCycleTrack() {
        EncodingManager em = createEncodingManager("ibc");
        IBCBikePriorityParser parser = new IBCBikePriorityParser(em);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());
        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "secondary");
        way.setTag("NACTO", "Two-Way Cycle Track");
        parser.handleWayTags(0, edgeIntAccess, way, new IntsRef(2));
        assertEquals(1.4, em.getDecimalEncodedValue(VehiclePriority.key("ibc")).getDecimal(false, 0, edgeIntAccess), 0.01);
    }

    private static EncodingManager createEncodingManager(String profile) {
        return new EncodingManager.Builder()
                .add(VehicleAccess.create(profile))
                .add(VehicleSpeed.create(profile, 4, 2, false))
                .add(VehiclePriority.create(profile, 4, PriorityCode.getFactor(1), false))
                .add(Smoothness.create())
                .add(RouteNetwork.create(BikeNetwork.KEY))
                .build();
    }
}
