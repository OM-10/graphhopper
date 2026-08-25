package com.graphhopper.routing.util.parsers;

import com.graphhopper.reader.ReaderWay;
import com.graphhopper.routing.ev.ArrayEdgeIntAccess;
import com.graphhopper.routing.ev.IntEncodedValue;
import com.graphhopper.routing.ev.LTSRating;
import com.graphhopper.routing.util.EncodingManager;
import com.graphhopper.storage.IntsRef;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OSMLtsRatingParserTest {

    @Test
    public void testParseLtsTag() {
        IntEncodedValue ltsEnc = LTSRating.create();
        EncodingManager em = new EncodingManager.Builder().add(ltsEnc).build();
        OSMLtsRatingParser parser = new OSMLtsRatingParser(ltsEnc);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());

        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "primary");
        way.setTag("lts", "3");
        parser.handleWayTags(0, edgeIntAccess, way, new IntsRef(2));

        assertEquals(3, ltsEnc.getInt(false, 0, edgeIntAccess));
    }

    @Test
    public void testComputesLtsWhenTagMissing() {
        IntEncodedValue ltsEnc = LTSRating.create();
        EncodingManager em = new EncodingManager.Builder().add(ltsEnc).build();
        OSMLtsRatingParser parser = new OSMLtsRatingParser(ltsEnc);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());

        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "residential");
        way.setTag("lanes", "2");
        way.setTag("AADT", "500");
        way.setTag("maxspeed", "25");
        parser.handleWayTags(0, edgeIntAccess, way, new IntsRef(2));

        // 1 lane/dir after split, AADT/2=250 <=750, maxspeed 25 -> LTS 1
        assertEquals(1, ltsEnc.getInt(false, 0, edgeIntAccess));
    }

    @Test
    public void testPrimaryDefaultsToHighStressWithoutTag() {
        IntEncodedValue ltsEnc = LTSRating.create();
        EncodingManager em = new EncodingManager.Builder().add(ltsEnc).build();
        OSMLtsRatingParser parser = new OSMLtsRatingParser(ltsEnc);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());

        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "primary");
        way.setTag("lanes", "4");
        parser.handleWayTags(0, edgeIntAccess, way, new IntsRef(2));

        int lts = ltsEnc.getInt(false, 0, edgeIntAccess);
        assertTrue(lts >= 3 && lts <= 4, "primary should be LTS 3 or 4, was " + lts);
    }

    @Test
    public void testExplicitTagWinsOverComputation() {
        IntEncodedValue ltsEnc = LTSRating.create();
        EncodingManager em = new EncodingManager.Builder().add(ltsEnc).build();
        OSMLtsRatingParser parser = new OSMLtsRatingParser(ltsEnc);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());

        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "primary");
        way.setTag("lanes", "4");
        way.setTag("lts", "1");
        parser.handleWayTags(0, edgeIntAccess, way, new IntsRef(2));

        assertEquals(1, ltsEnc.getInt(false, 0, edgeIntAccess));
    }

    @Test
    public void testInvalidLtsTagFallsBackToCompute() {
        IntEncodedValue ltsEnc = LTSRating.create();
        EncodingManager em = new EncodingManager.Builder().add(ltsEnc).build();
        OSMLtsRatingParser parser = new OSMLtsRatingParser(ltsEnc);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());

        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "residential");
        way.setTag("lts", "5");
        way.setTag("lanes", "2");
        way.setTag("AADT", "400");
        way.setTag("maxspeed", "25");
        parser.handleWayTags(0, edgeIntAccess, way, new IntsRef(2));

        assertEquals(1, ltsEnc.getInt(false, 0, edgeIntAccess));
    }

    @Test
    public void testParseLtsRatingHelper() {
        assertEquals(1, OSMLtsRatingParser.parseLtsRating("1"));
        assertEquals(4, OSMLtsRatingParser.parseLtsRating("4"));
        assertEquals(0, OSMLtsRatingParser.parseLtsRating(null));
        assertEquals(0, OSMLtsRatingParser.parseLtsRating("invalid"));
    }

    @Test
    public void testClassifyStressMatchesScript() {
        assertEquals(1, OSMLtsRatingParser.classifyStress(1, 500, 25));
        assertEquals(2, OSMLtsRatingParser.classifyStress(1, 500, 30));
        assertEquals(4, OSMLtsRatingParser.classifyStress(2, 9000, 40));
    }
}
