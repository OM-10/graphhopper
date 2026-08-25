package com.graphhopper.routing.util.parsers;

import com.graphhopper.reader.ReaderWay;
import com.graphhopper.routing.ev.EdgeIntAccess;
import com.graphhopper.routing.ev.IntEncodedValue;
import com.graphhopper.storage.IntsRef;

/**
 * Imports Level of Traffic Stress (LTS) onto edges.
 * <p>
 * Prefer an explicit OSM {@code lts} tag (1–4). When missing, compute LTS using the same
 * rules as CRANC {@code OSM_scripts/LTS_Script.js} from highway / lanes / maxspeed / AADT.
 */
public class OSMLtsRatingParser implements TagParser {

    private final IntEncodedValue ltsRatingEnc;

    public OSMLtsRatingParser(IntEncodedValue ltsRatingEnc) {
        this.ltsRatingEnc = ltsRatingEnc;
    }

    @Override
    public void handleWayTags(int edgeId, EdgeIntAccess edgeIntAccess, ReaderWay way, IntsRef relationFlags) {
        int ltsRating = parseLtsRating(way.getTag("lts"));
        if (ltsRating == 0)
            ltsRating = computeLtsFromWayAttributes(way);
        if (ltsRating != 0)
            ltsRatingEnc.setInt(false, edgeId, edgeIntAccess, ltsRating);
    }

    static int parseLtsRating(String ltsValue) {
        if (ltsValue == null)
            return 0;
        return switch (ltsValue) {
            case "1" -> 1;
            case "2" -> 2;
            case "3" -> 3;
            case "4" -> 4;
            default -> 0;
        };
    }

    /**
     * Port of CRANC LTS_Script.js stress classification.
     * Returns 1=low, 2=moderate-low, 3=moderate-high, 4=high; 0 if highway is missing.
     */
    static int computeLtsFromWayAttributes(ReaderWay way) {
        String highway = way.getTag("highway");
        if (highway == null)
            return 0;

        int lanes = parsePositiveInt(way.getTag("lanes"), 2);
        boolean oneway = way.hasTag("oneway", "yes") || way.hasTag("oneway", "true") || way.hasTag("oneway", "1");
        boolean bidirectional = way.hasTag("oneway", "no") || !oneway;

        int lanePerDirection;
        double aadt = parseAadt(way);

        if (!way.hasTag("lanes")) {
            lanePerDirection = 1;
            aadt = aadt / 2.0;
        } else if (oneway && lanes > 1) {
            lanePerDirection = lanes;
        } else if (bidirectional && lanes > 1) {
            lanePerDirection = Math.max(1, lanes / 2);
            aadt = aadt / 2.0;
        } else if (lanes == 1) {
            lanePerDirection = 1;
            aadt = aadt / 2.0;
        } else {
            lanePerDirection = Math.max(1, lanes / 2);
            aadt = aadt / 2.0;
        }

        double maxspeed = parseMaxspeedMph(way, highway);
        return classifyStress(lanePerDirection, aadt, maxspeed);
    }

    static int classifyStress(int lanePerDirection, double aadt, double maxspeed) {
        String level;
        if (lanePerDirection == 1) {
            if (aadt <= 750) {
                if (maxspeed <= 25)
                    level = "low";
                else if (maxspeed >= 30 && maxspeed <= 35)
                    level = "moderate-low";
                else
                    level = "moderate-high";
            } else if (aadt <= 1500) {
                if (maxspeed <= 30)
                    level = "moderate-low";
                else if (maxspeed >= 35 && maxspeed <= 45)
                    level = "moderate-high";
                else
                    level = "high";
            } else if (aadt <= 3000) {
                if (maxspeed <= 20)
                    level = "moderate-low";
                else if (maxspeed >= 25 && maxspeed <= 35)
                    level = "moderate-high";
                else
                    level = "high";
            } else {
                if (maxspeed <= 35)
                    level = "moderate-high";
                else
                    level = "high";
            }
        } else if (lanePerDirection == 2) {
            if (aadt <= 8000) {
                level = maxspeed <= 35 ? "moderate-high" : "high";
            } else {
                level = maxspeed <= 25 ? "moderate-high" : "high";
            }
        } else {
            level = maxspeed <= 25 ? "moderate-high" : "high";
        }

        return switch (level) {
            case "low" -> 1;
            case "moderate-low" -> 2;
            case "moderate-high" -> 3;
            default -> 4;
        };
    }

    static double parseAadt(ReaderWay way) {
        String raw = way.getTag("AADT");
        if (raw == null)
            raw = way.getTag("aadt");
        if (raw == null)
            return 0;
        try {
            double v = Double.parseDouble(raw.replaceAll("[^\\d.-]", ""));
            return Double.isNaN(v) ? 0 : Math.max(0, v);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    static double parseMaxspeedMph(ReaderWay way, String highway) {
        String raw = way.getTag("maxspeed");
        if (raw != null) {
            try {
                String digits = raw.replaceAll("[^\\d.-]", "");
                if (!digits.isEmpty()) {
                    // Match LTS_Script.js: strip non-digits and use the number as-is for thresholds
                    double v = Double.parseDouble(digits);
                    if (!Double.isNaN(v))
                        return Math.max(0, v);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return defaultMaxspeedMph(highway);
    }

    /**
     * Defaults from LTS_Script.js (US mph values used as thresholds in that script).
     */
    static double defaultMaxspeedMph(String highway) {
        return switch (highway) {
            case "cycleway", "footway", "track", "pedestrian" -> 0;
            case "path" -> 10;
            case "residential" -> 25;
            case "tertiary", "tertiary_link" -> 30;
            case "service" -> 35;
            case "secondary", "secondary_link" -> 55;
            case "primary", "primary_link" -> 65;
            default -> 25;
        };
    }

    private static int parsePositiveInt(String raw, int defaultValue) {
        if (raw == null)
            return defaultValue;
        try {
            int v = Integer.parseInt(raw.replaceAll("[^\\d]", ""));
            return v > 0 ? v : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
