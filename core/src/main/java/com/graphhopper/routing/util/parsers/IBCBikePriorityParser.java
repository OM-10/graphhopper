package com.graphhopper.routing.util.parsers;

import com.graphhopper.reader.ReaderWay;
import com.graphhopper.routing.ev.DecimalEncodedValue;
import com.graphhopper.routing.ev.EdgeIntAccess;
import com.graphhopper.routing.ev.EncodedValueLookup;
import com.graphhopper.routing.util.FerrySpeedCalculator;
import com.graphhopper.routing.util.PriorityCode;
import com.graphhopper.storage.IntsRef;

import java.util.HashSet;
import java.util.Set;
import java.util.TreeMap;

import static com.graphhopper.routing.util.PriorityCode.UNCHANGED;

public class IBCBikePriorityParser extends BikeCommonPriorityParser {

    private final Set<String> unpavedSurfaceTags = new HashSet<>();

    public IBCBikePriorityParser(EncodedValueLookup lookup) {
        this(lookup.getDecimalEncodedValue(com.graphhopper.routing.ev.VehiclePriority.key("ibc")));
    }

    protected IBCBikePriorityParser(DecimalEncodedValue priorityEnc) {
        super(priorityEnc);

        unpavedSurfaceTags.add("dirt");
        unpavedSurfaceTags.add("grass");
        unpavedSurfaceTags.add("gravel");
        unpavedSurfaceTags.add("ground");
        unpavedSurfaceTags.add("earth");
        unpavedSurfaceTags.add("mud");
        unpavedSurfaceTags.add("sand");

        preferHighwayTags.add("service");
        preferHighwayTags.add("tertiary");
        preferHighwayTags.add("tertiary_link");
        preferHighwayTags.add("residential");
        preferHighwayTags.add("unclassified");
        setSpecificClassBicycle("touring");
    }

    @Override
    public void handleWayTags(int edgeId, EdgeIntAccess edgeIntAccess, ReaderWay way, IntsRef relationFlags) {
        String highwayValue = way.getTag("highway");
        if (highwayValue == null && !FerrySpeedCalculator.isFerry(way)) return;

        TreeMap<Double, Integer> weightToPrioMap = new TreeMap<>();
        weightToPrioMap.put(0d, UNCHANGED.getValue());
        collectRaw(way, weightToPrioMap);

        int prio = weightToPrioMap.lastEntry().getValue();
        priorityEnc.setDecimal(false, edgeId, edgeIntAccess, PriorityCode.getValue(prio));
    }

    void collectRaw(ReaderWay way, TreeMap<Double, Integer> weightToPrioMap) {
        String surface = way.getTag("surface");

        if (way.hasTag("NACTO", "Two-Way Cycle Track") || way.hasTag("NACTO", "One-Way Protected Cycle Track") || way.hasTag("NACTO", "Raised Cycle Track")) {
            weightToPrioMap.put(100d, 14);
        } else if (way.hasTag("NACTO", "Buffered Bike Lane")) {
            weightToPrioMap.put(100d, 13);
        } else if (way.hasTag("highway", "residential") && (way.hasTag("NACTO", "Conventional Bike Lane") || way.hasTag("NACTO", "Contra-Flow Bike Lane") || way.hasTag("NACTO", "Left-Side Bike Lane"))) {
            weightToPrioMap.put(100d, 12);
        } else if (way.hasTag("highway", "residential") && way.hasTag("NACTO", "Bicycle Boulevard")) {
            weightToPrioMap.put(100d, 11);
        } else if (way.hasTag("highway", "residential")) {
            if (unpavedSurfaceTags.contains(surface))
                weightToPrioMap.put(100d, 9);
            weightToPrioMap.put(100d, 10);
        } else if (way.hasTag("highway", "footway")) {
            weightToPrioMap.put(100d, 8);
        } else if (way.hasTag("NACTO", "Conventional Bike Lane") || way.hasTag("NACTO", "Contra-Flow Bike Lane") || way.hasTag("NACTO", "Left-Side Bike Lane")) {
            weightToPrioMap.put(100d, 7);
        } else if (way.hasTag("NACTO", "Bicycle Boulevard")) {
            weightToPrioMap.put(100d, 6);
        } else if (way.hasTag("highway", "service")) {
            weightToPrioMap.put(100d, 5);
        } else if (way.hasTag("highway", "tertiary")) {
            weightToPrioMap.put(100d, 5);
        } else if (way.hasTag("highway", "secondary")) {
            weightToPrioMap.put(100d, 4);
        } else if (way.hasTag("highway", "primary")) {
            weightToPrioMap.put(100d, 3);
        } else if (way.hasTag("highway", "trunk")) {
            weightToPrioMap.put(100d, 2);
        } else if (way.hasTag("highway", "motorway")) {
            weightToPrioMap.put(100d, 1);
        } else {
            TreeMap<Double, PriorityCode> enumMap = new TreeMap<>();
            enumMap.put(0d, UNCHANGED);
            super.collect(way, isBikeDesignated(way), enumMap);
            weightToPrioMap.put(100d, enumMap.lastEntry().getValue().getValue());
        }
    }
}
