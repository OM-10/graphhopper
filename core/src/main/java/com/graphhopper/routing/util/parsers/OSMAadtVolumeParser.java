package com.graphhopper.routing.util.parsers;

import com.graphhopper.reader.ReaderWay;
import com.graphhopper.routing.ev.DecimalEncodedValue;
import com.graphhopper.routing.ev.EdgeIntAccess;
import com.graphhopper.storage.IntsRef;

public class OSMAadtVolumeParser implements TagParser {

    private final DecimalEncodedValue aadtVolumeEnc;

    public OSMAadtVolumeParser(DecimalEncodedValue aadtVolumeEnc) {
        this.aadtVolumeEnc = aadtVolumeEnc;
    }

    @Override
    public void handleWayTags(int edgeId, EdgeIntAccess edgeIntAccess, ReaderWay way, IntsRef relationFlags) {
        double aadtVolume = 0;
        String aadtTag = way.getTag("AADT");
        if (aadtTag == null)
            aadtTag = way.getTag("aadt");
        if (aadtTag != null) {
            try {
                double parsed = Double.parseDouble(aadtTag.replaceAll("[^\\d.-]", ""));
                if (!Double.isNaN(parsed))
                    aadtVolume = Math.max(0, parsed);
            } catch (NumberFormatException ignored) {
            }
        }
        aadtVolumeEnc.setDecimal(false, edgeId, edgeIntAccess, aadtVolume);
        if (aadtVolumeEnc.isStoreTwoDirections())
            aadtVolumeEnc.setDecimal(true, edgeId, edgeIntAccess, aadtVolume);
    }
}
