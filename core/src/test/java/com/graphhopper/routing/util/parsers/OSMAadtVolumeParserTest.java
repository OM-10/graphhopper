package com.graphhopper.routing.util.parsers;

import com.graphhopper.reader.ReaderWay;
import com.graphhopper.routing.ev.AadtVolume;
import com.graphhopper.routing.ev.ArrayEdgeIntAccess;
import com.graphhopper.routing.ev.DecimalEncodedValue;
import com.graphhopper.routing.util.EncodingManager;
import com.graphhopper.storage.IntsRef;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OSMAadtVolumeParserTest {

    @Test
    public void testParseAadtTag() {
        DecimalEncodedValue aadtEnc = AadtVolume.create();
        EncodingManager em = new EncodingManager.Builder().add(aadtEnc).build();
        OSMAadtVolumeParser parser = new OSMAadtVolumeParser(aadtEnc);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());

        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "primary");
        way.setTag("aadt", "12000");
        parser.handleWayTags(0, edgeIntAccess, way, new IntsRef(2));

        assertEquals(12000, aadtEnc.getDecimal(false, 0, edgeIntAccess), 0.1);
    }

    @Test
    public void testMissingAadtTagDefaultsToZero() {
        DecimalEncodedValue aadtEnc = AadtVolume.create();
        EncodingManager em = new EncodingManager.Builder().add(aadtEnc).build();
        OSMAadtVolumeParser parser = new OSMAadtVolumeParser(aadtEnc);
        ArrayEdgeIntAccess edgeIntAccess = ArrayEdgeIntAccess.createFromBytes(em.getBytesForFlags());

        ReaderWay way = new ReaderWay(1);
        way.setTag("highway", "primary");
        parser.handleWayTags(0, edgeIntAccess, way, new IntsRef(2));

        assertEquals(0, aadtEnc.getDecimal(false, 0, edgeIntAccess), 0.1);
    }
}
