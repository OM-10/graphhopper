package com.graphhopper.resources;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.graphhopper.GHRequest;
import com.graphhopper.GHResponse;
import com.graphhopper.GraphHopper;

import com.graphhopper.http.ProfileResolver;
import com.graphhopper.util.PMap;
import com.graphhopper.util.shapes.GHPoint;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.index.strtree.STRtree;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;


import static com.conveyal.gtfs.model.Shape.geometryFactory;

@Path("analysis")
public class AnalysisResource {
    private static final Logger logger = LoggerFactory.getLogger(AnalysisResource.class);

    private final GraphHopper graphHopper;

    private final IsochroneResource isochroneResource;

    private final ProfileResolver profileResolver;


    @Inject
    public AnalysisResource(GraphHopper graphHopper, IsochroneResource isochroneResource, ProfileResolver profileResolver) {
        this.graphHopper = graphHopper;
        this.isochroneResource = isochroneResource;
        this.profileResolver = profileResolver;
    }

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public Response doGet() {

        String profile = "saf";

//        String accessibilityData = "GrocerySchoolsMPO";
//
//        performSchoolAccessibilityAnalysis("ibc_centroid_pag_school_missing_points_coordinated", accessibilityData, profile);
//        performGroceryAccessibilityAnalysis("ibc_centroid_pag_grocery_missing_points_coordinated", accessibilityData, profile);

        String accessibilityData = "employment";

        performEmploymentAccessibilityAnalysis(accessibilityData, profile);

//        String[] dataFiles = {"centroid_pag_s1", "centroid_pag_s2", "centroid_pag_s6"};
//
//        for(String dataFile: dataFiles) {
//            performSchoolAccessibilityAnalysis("ibc_centroid_pag_employment_missing_points_coordinated", accessibilityData, profile);
//            performGroceryAccessibilityAnalysis(dataFile, accessibilityData, profile);
//        }

//        performCrashAnalysis(profile);
        return Response.ok("finalJson").build();
    }

    private void performSchoolAccessibilityAnalysis(String mpoDataFile, String accessibilityDataFile, String profile) {

        STRtree schoolsTree = new STRtree();

        String gridID;

        List<AccessibilityDocument> schoolAccessibilityDocuments = new ArrayList<>();
        List<LTSDocument> schoolLtsDocs = new ArrayList<>();

        ObjectMapper mapper = new ObjectMapper();

        try(FileInputStream geoDataStream = new FileInputStream(System.getProperty("user.dir") + File.separator + accessibilityDataFile + ".geojson")) {
            JsonNode rootNode = mapper.readTree(geoDataStream);

            JsonNode features = rootNode.path("features");

            for (JsonNode feature : features) {
                JsonNode geometry = feature.path("geometry");
                String type = geometry.path("type").asText();

                if (type.equals("Point")) {
                    // Access the coordinates of the point
                    JsonNode coordinates = geometry.path("coordinates");

                    double lon = coordinates.get(0).asDouble();
                    double lat = coordinates.get(1).asDouble();

                    Point point = geometryFactory.createPoint(new Coordinate(lon, lat));

                    JsonNode property = feature.path("properties");

                    String storeType = property.get("TYPE").asText();

                    if(storeType.equals("S")) {
                        schoolsTree.insert(point.getEnvelopeInternal(), point);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        schoolsTree.build();

        List<Point> schoolTreePoints;

        List<AccessibilityMeasure> schoolAccessibilityMeasures = new ArrayList<>();
        List<LTSMeasure> schoolLtsMeasures = new ArrayList<>();

        List<String> missingPointsOfSchool = new LinkedList<>();

        try(FileInputStream centroidsStream = new FileInputStream(System.getProperty("user.dir") + File.separator + "MPOCentroids"  + File.separator + mpoDataFile + ".json")) {
            JsonNode centroidsNode = mapper.readTree(centroidsStream);

            JsonNode centroidFeatures = centroidsNode.path("features");

            float lts1Percentage;
            float lts2Percentage;
            float lts3Percentage;
            float lts4Percentage;

            double lts1Distance;
            double lts2Distance;
            double lts3Distance;
            double lts4Distance;

            for(JsonNode feature : centroidFeatures) {
                JsonNode geometry = feature.path("geometry");
                String type = geometry.path("type").asText();

                if (type.equals("Point")) {

                    JsonNode coordinates = geometry.path("coordinates");

                    double lon = coordinates.get(0).asDouble();
                    double lat = coordinates.get(1).asDouble();
//                    double lon = -111.61381735599883;
//                    double lat = 35.212081054357476;

                    GHPoint from = GHPoint.fromString(lat + "," + lon);

                    JsonNode property = feature.path("properties");

                    gridID = property.get("GRID_ID2").toString().replace("\"", " ");

                    logger.info("Grid ID {}", gridID);
                    try {

                        ArrayList<Polygon> isoline = isochroneResource.getIsochrone(lat + "," + lon, profile, 3600L, 12);

                        schoolAccessibilityMeasures.clear();
                        schoolLtsMeasures.clear();

                        for (int i = 0; i < isoline.size(); i++) {

                            schoolTreePoints = schoolsTree.query(isoline.get(i).getEnvelopeInternal());

                            int schoolTreeSize = schoolTreePoints.size();

                            lts1Distance = 0;
                            lts2Distance = 0;
                            lts3Distance = 0;
                            lts4Distance = 0;

                            lts1Percentage = 0;
                            lts2Percentage = 0;
                            lts3Percentage = 0;
                            lts4Percentage = 0;


                            if (schoolTreeSize > 0) {

                                for (Point point : schoolTreePoints) {

                                    GHPoint to = GHPoint.create(point);
                                    GHRequest request = prepareGHRequestRequestObject(profile, from, to);

                                    GHResponse routeAnalysis = getRouteAnalysis(request);

                                    if(routeAnalysis != null && routeAnalysis.getAll() != null &&  routeAnalysis.getAll().size() > 0) {
                                        lts1Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts1Ways()) ? 0 : routeAnalysis.getAll().get(0).getDistanceOfLts1Ways();
                                        lts2Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts2Ways()) ? 0 : routeAnalysis.getAll().get(0).getDistanceOfLts2Ways();
                                        lts3Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts3Ways()) ? 0 : routeAnalysis.getAll().get(0).getDistanceOfLts3Ways();
                                        lts4Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts4Ways()) ? 0 : routeAnalysis.getAll().get(0).getDistanceOfLts4Ways();

                                        lts1Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts1WaysPercentage()) ? 0 : routeAnalysis.getAll().get(0).getLts1WaysPercentage();
                                        lts2Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts2WaysPercentage()) ? 0 : routeAnalysis.getAll().get(0).getLts2WaysPercentage();
                                        lts3Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts3WaysPercentage()) ? 0 : routeAnalysis.getAll().get(0).getLts3WaysPercentage();
                                        lts4Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts4WaysPercentage()) ? 0 : routeAnalysis.getAll().get(0).getLts4WaysPercentage();
                                    } else {
                                        logger.info("Point Not Found Lon {} Lat {}", to.lat, to.lon);
                                        schoolTreeSize -= 1;
                                    }
                                }

                                if(schoolTreeSize > 0) {

                                    schoolAccessibilityMeasures.add(new AccessibilityMeasure((i + 1) * 5, schoolTreeSize));

                                    LTSMeasure ltsMeasure = new LTSMeasure((i + 1) * 5, String.valueOf(lts1Distance), String.valueOf(lts2Distance), String.valueOf(lts3Distance), String.valueOf(lts4Distance),
                                            String.valueOf((lts1Percentage / schoolTreeSize)), String.valueOf((lts2Percentage / schoolTreeSize)), String.valueOf((lts3Percentage / schoolTreeSize)), String.valueOf((lts4Percentage / schoolTreeSize)));

                                    schoolLtsMeasures.add(ltsMeasure);
                                }

                                schoolTreePoints.clear();
                            }

                        }

                        schoolLtsDocs.add(getLtsDocument(gridID, schoolLtsMeasures));

                        schoolAccessibilityDocuments.add(getAccessibilityDocument(gridID, schoolAccessibilityMeasures));

                        if(isoline != null) {
                            isoline.clear();
                        }
                    } catch (Exception ex) {
                        missingPointsOfSchool.add(gridID);
                        schoolAccessibilityMeasures.clear();
                        schoolLtsMeasures.clear();
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        logger.info("Generating School Accessibility Document");
        CSVDocumentGenerator.generateAccessibilityCsvDocument(schoolAccessibilityDocuments, "school", mpoDataFile, profile);
        logger.info("Generating School LTS Accessibility Document");
        CSVDocumentGenerator.generateLtsCsvDocument(schoolLtsDocs, "school", mpoDataFile, profile);
        logger.info("Generating School Missing Points Document");
        CSVDocumentGenerator.generateMissingPointsDocument(missingPointsOfSchool, "school", mpoDataFile, profile);

        logger.info("Count of Points Not Found {}", missingPointsOfSchool.size());

        schoolAccessibilityDocuments.clear();
        schoolLtsDocs.clear();
        missingPointsOfSchool.clear();
    }

    private void performGroceryAccessibilityAnalysis(String mpoDataFile, String accessibilityDataFile, String profile) {

        STRtree groceryTree = new STRtree();

        String gridID;

        List<AccessibilityDocument> groceryAccessibilityDocuments = new ArrayList<>();
        List<LTSDocument> groceryLtsDocs = new ArrayList<>();

        ObjectMapper mapper = new ObjectMapper();

        try(FileInputStream geoDataStream = new FileInputStream(System.getProperty("user.dir") + File.separator + accessibilityDataFile + ".geojson")) {
            JsonNode rootNode = mapper.readTree(geoDataStream);

            JsonNode features = rootNode.path("features");

            for (JsonNode feature : features) {
                JsonNode geometry = feature.path("geometry");
                String type = geometry.path("type").asText();

                if (type.equals("Point")) {
                    // Access the coordinates of the point
                    JsonNode coordinates = geometry.path("coordinates");

                    double lon = coordinates.get(0).asDouble();
                    double lat = coordinates.get(1).asDouble();

                    Point point = geometryFactory.createPoint(new Coordinate(lon, lat));

                    JsonNode property = feature.path("properties");

                    String storeType = property.get("TYPE").asText();

                    if(storeType.equals("G")) {
                        groceryTree.insert(point.getEnvelopeInternal(), point);
                    }
                }
            }
        }  catch (IOException e) {
            throw new RuntimeException(e);
        }

        groceryTree.build();

        List<Point> groceryTreePoints;

        List<AccessibilityMeasure> groceryAccessibilityMeasures = new ArrayList<>();
        List<LTSMeasure> groceryLtsMeasures = new ArrayList<>();

        List<String> missingPointsOfGrocery = new LinkedList<>();

        try(FileInputStream centroidsStream = new FileInputStream(System.getProperty("user.dir") + File.separator + "MPOCentroids"  + File.separator + mpoDataFile +".json")) {

            JsonNode centroidsNode = mapper.readTree(centroidsStream);

            JsonNode centroidFeatures = centroidsNode.path("features");

            float lts1Percentage;
            float lts2Percentage;
            float lts3Percentage;
            float lts4Percentage;

            double lts1Distance;
            double lts2Distance;
            double lts3Distance;
            double lts4Distance;

            for(JsonNode feature : centroidFeatures) {
                JsonNode geometry = feature.path("geometry");
                String type = geometry.path("type").asText();

                if (type.equals("Point")) {
                    JsonNode coordinates = geometry.path("coordinates");
                    double lon = coordinates.get(0).asDouble();
                    double lat = coordinates.get(1).asDouble();

//                double lon = -111.61381735599883;
//                double lat = 35.212081054357476;
                    GHPoint from = GHPoint.fromString(lat + "," + lon);

                    JsonNode property = feature.path("properties");

                    gridID = property.get("GRID_ID2").toString().replace("\"", " ");

                    logger.info("Grid ID {}", gridID);

                    try {
                        ArrayList<Polygon> isoline = isochroneResource.getIsochrone(lat + "," + lon, profile, 3600L, 12);

                        groceryAccessibilityMeasures.clear();
                        groceryLtsMeasures.clear();

                        for(int i = 0; i < isoline.size(); i++) {
                            groceryTreePoints = groceryTree.query(isoline.get(i).getEnvelopeInternal());

                            int groceryTreeSize = groceryTreePoints.size();

                            lts1Distance = 0;
                            lts2Distance = 0;
                            lts3Distance = 0;
                            lts4Distance = 0;

                            lts1Percentage = 0;
                            lts2Percentage = 0;
                            lts3Percentage = 0;
                            lts4Percentage = 0;


                            if(groceryTreeSize > 0) {

                                for(Point point : groceryTreePoints) {
                                    GHPoint to = GHPoint.create(point);
                                    GHRequest request = prepareGHRequestRequestObject(profile, from, to);

                                    GHResponse routeAnalysis = getRouteAnalysis(request);

                                    if(routeAnalysis != null && routeAnalysis.getAll() != null &&  routeAnalysis.getAll().size() > 0) {
                                        lts1Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts1Ways()) ? 0 :  routeAnalysis.getAll().get(0).getDistanceOfLts1Ways();
                                        lts2Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts2Ways()) ? 0 :  routeAnalysis.getAll().get(0).getDistanceOfLts2Ways();
                                        lts3Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts3Ways()) ? 0 :  routeAnalysis.getAll().get(0).getDistanceOfLts3Ways();
                                        lts4Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts4Ways()) ? 0 :  routeAnalysis.getAll().get(0).getDistanceOfLts4Ways();

                                        lts1Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts1WaysPercentage()) ? 0 :  routeAnalysis.getAll().get(0).getLts1WaysPercentage();
                                        lts2Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts2WaysPercentage()) ? 0 :  routeAnalysis.getAll().get(0).getLts2WaysPercentage();
                                        lts3Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts3WaysPercentage()) ? 0 :  routeAnalysis.getAll().get(0).getLts3WaysPercentage();
                                        lts4Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts4WaysPercentage()) ? 0 :  routeAnalysis.getAll().get(0).getLts4WaysPercentage();
                                    } else {
                                        logger.info("Point Not Found Lon {} Lat {}", to.lat, to.lon);
                                        groceryTreeSize -= 1;
                                    }
                                }

                                if(groceryTreeSize > 0) {
                                    groceryAccessibilityMeasures.add(new AccessibilityMeasure((i + 1) * 5, groceryTreeSize));

                                    LTSMeasure ltsMeasure = new LTSMeasure((i + 1) * 5, String.valueOf(lts1Distance), String.valueOf(lts2Distance), String.valueOf(lts3Distance), String.valueOf(lts4Distance),
                                            String.valueOf((lts1Percentage/groceryTreeSize)), String.valueOf((lts2Percentage/groceryTreeSize)), String.valueOf((lts3Percentage/groceryTreeSize)), String.valueOf((lts4Percentage/groceryTreeSize)));

                                    groceryLtsMeasures.add(ltsMeasure);
                                }

                                groceryTreePoints.clear();
                            }

                        }

                        groceryLtsDocs.add(getLtsDocument(gridID, groceryLtsMeasures));

                        groceryAccessibilityDocuments.add(getAccessibilityDocument(gridID,  groceryAccessibilityMeasures));

                        if(isoline != null) {
                            isoline.clear();
                        }

                    } catch(Exception ex) {
                        missingPointsOfGrocery.add(gridID);
                        groceryAccessibilityMeasures.clear();
                        groceryLtsMeasures.clear();
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        logger.info("Generating Grocery Accessibility Document");
        CSVDocumentGenerator.generateAccessibilityCsvDocument(groceryAccessibilityDocuments, "grocery", mpoDataFile, profile);
        logger.info("Generating Grocery Accessibility LTS Document");
        CSVDocumentGenerator.generateLtsCsvDocument(groceryLtsDocs, "grocery", mpoDataFile, profile);
        logger.info("Generating Grocery Missing Points Document");
        CSVDocumentGenerator.generateMissingPointsDocument(missingPointsOfGrocery, "grocery", mpoDataFile, profile);

        logger.info("Count of Points Not Found {}", missingPointsOfGrocery.size());

        groceryAccessibilityDocuments.clear();
        groceryLtsDocs.clear();
        missingPointsOfGrocery.clear();
    }

    private void performEmploymentAccessibilityAnalysis(String accessibilityDataFile, String profile) {

        STRtree employmentTree = new STRtree();

        Map<String, Integer> storesByLocation = new HashMap<>();

        ObjectMapper mapper = new ObjectMapper();

        try(FileInputStream geoDataStream = new FileInputStream(System.getProperty("user.dir") + File.separator + accessibilityDataFile + ".json")) {
            JsonNode rootNode = mapper.readTree(geoDataStream);

            JsonNode features = rootNode.path("features");

            for (JsonNode feature : features) {

                JsonNode geometry = feature.path("geometry");
                String type = geometry.path("type").asText();

                if (type.equals("Point")) {
                    // Access the coordinates of the point
                    JsonNode coordinates = geometry.path("coordinates");

                    double lon = coordinates.get(0).asDouble();
                    double lat = coordinates.get(1).asDouble();

                    Point point = geometryFactory.createPoint(new Coordinate(lon, lat));

                    JsonNode property = feature.path("properties");

                    String jobs = property.get("azemp_jobs").asText();

                    storesByLocation.put(lat + "," + lon, Integer.valueOf(jobs));

                    employmentTree.insert(point.getEnvelopeInternal(), point);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        employmentTree.build();

        String[] dataFiles = {"pag10"};

        logger.info("Generating analysis for " + profile + " - " + dataFiles[0]);

        for(String dataFile: dataFiles) {
            computeEmploymentAccessMeasures(employmentTree, storesByLocation, profile, dataFile);
        }
    }

    private void computeEmploymentAccessMeasures(STRtree employmentTree, Map<String, Integer> storesByLocation, String profile, String mpoDataFile) {
        String gridID;

        ObjectMapper mapper = new ObjectMapper();

        List<AccessibilityDocument> employmentAccessibilityDocuments = new ArrayList<>();
        List<LTSDocument> employmentLtsDocs = new ArrayList<>();

        List<Point> employeeTreePoints;

        List<AccessibilityMeasure> employmentAccessibilityMeasures = new ArrayList<>();
        List<LTSMeasure> employeeLtsMeasures = new ArrayList<>();

        List<String> missingPointsOfEmployment = new LinkedList<>();

        try(FileInputStream centroidsStream = new FileInputStream(System.getProperty("user.dir") + File.separator + "MPOCentroids"  + File.separator + mpoDataFile +".json")) {

            JsonNode centroidsNode = mapper.readTree(centroidsStream);

            JsonNode centroidFeatures = centroidsNode.path("features");

            float lts1Percentage;
            float lts2Percentage;
            float lts3Percentage;
            float lts4Percentage;

            double lts1Distance;
            double lts2Distance;
            double lts3Distance;
            double lts4Distance;

            int numberOfStores;

            for(JsonNode feature : centroidFeatures) {
                JsonNode geometry = feature.path("geometry");
                String type = geometry.path("type").asText();

                if (type.equals("Point")) {

                    JsonNode coordinates = geometry.path("coordinates");
                    double lon = coordinates.get(0).asDouble();
                    double lat = coordinates.get(1).asDouble();

//                double lon = -113.1220329872792;
//                double lat = 32.518615571027773;

                    GHPoint from = GHPoint.fromString(lat + "," + lon);

                    JsonNode property = feature.path("properties");

                    gridID = property.get("GRID_ID2").toString().replace("\"", " ");

                    logger.info("Grid ID {}", gridID);

                    try {

                        ArrayList<Polygon> isoline = isochroneResource.getIsochrone(lat + "," + lon, profile, 3600L, 12);

                        employmentAccessibilityMeasures.clear();
                        employeeLtsMeasures.clear();

                        for(int i = 0; i < isoline.size(); i++) {

                            employeeTreePoints = employmentTree.query(isoline.get(i).getEnvelopeInternal());

                            int employeeTreeSize = employeeTreePoints.size();

                            lts1Distance = 0;
                            lts2Distance = 0;
                            lts3Distance = 0;
                            lts4Distance = 0;

                            lts1Percentage = 0;
                            lts2Percentage = 0;
                            lts3Percentage = 0 ;
                            lts4Percentage = 0;

                            numberOfStores = 0;

                            if(employeeTreeSize > 0) {

                                for(Point point : employeeTreePoints) {

                                    GHPoint to = GHPoint.create(point);

                                    GHRequest request = prepareGHRequestRequestObject(profile, from, to);

                                    GHResponse routeAnalysis = getRouteAnalysis(request);

                                    if(routeAnalysis != null && routeAnalysis.getAll() != null &&  routeAnalysis.getAll().size() > 0) {

                                        numberOfStores += storesByLocation.getOrDefault(to.lat+ "," + to.lon, 0);

                                        lts1Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts1Ways()) ? 0 :  routeAnalysis.getAll().get(0).getDistanceOfLts1Ways();
                                        lts2Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts2Ways()) ? 0 :  routeAnalysis.getAll().get(0).getDistanceOfLts2Ways();
                                        lts3Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts3Ways()) ? 0 :  routeAnalysis.getAll().get(0).getDistanceOfLts3Ways();
                                        lts4Distance += Double.isNaN(routeAnalysis.getAll().get(0).getDistanceOfLts4Ways()) ? 0 :  routeAnalysis.getAll().get(0).getDistanceOfLts4Ways();

                                        lts1Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts1WaysPercentage()) ? 0 :  routeAnalysis.getAll().get(0).getLts1WaysPercentage();
                                        lts2Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts2WaysPercentage()) ? 0 :  routeAnalysis.getAll().get(0).getLts2WaysPercentage();
                                        lts3Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts3WaysPercentage()) ? 0 :  routeAnalysis.getAll().get(0).getLts3WaysPercentage();
                                        lts4Percentage += Float.isNaN(routeAnalysis.getAll().get(0).getLts4WaysPercentage()) ? 0 :  routeAnalysis.getAll().get(0).getLts4WaysPercentage();
                                    } else {
                                        logger.info("Point Not Found Lon {} Lat {}", to.lat, to.lon);
                                        employeeTreeSize -= 1;
                                    }
                                }

                                if(employeeTreeSize > 0) {
                                    LTSMeasure ltsMeasure = new LTSMeasure((i + 1) * 5, String.valueOf(lts1Distance), String.valueOf(lts2Distance), String.valueOf(lts3Distance), String.valueOf(lts4Distance),
                                            String.valueOf((lts1Percentage/employeeTreeSize)), String.valueOf((lts2Percentage/employeeTreeSize)), String.valueOf((lts3Percentage/employeeTreeSize)), String.valueOf((lts4Percentage/employeeTreeSize)));

                                    employeeLtsMeasures.add(ltsMeasure);

                                    employmentAccessibilityMeasures.add(new AccessibilityMeasure((i + 1) * 5, numberOfStores));
                                }

                                employeeTreePoints.clear();
                            }
                        }

                        employmentLtsDocs.add(getLtsDocument(gridID, employeeLtsMeasures));

                        employmentAccessibilityDocuments.add(getAccessibilityDocument(gridID,  employmentAccessibilityMeasures));

                        if(isoline != null) {
                            isoline.clear();
                        }
                    } catch(Exception ex) {
                        missingPointsOfEmployment.add(gridID);
                        employmentAccessibilityMeasures.clear();
                        employeeLtsMeasures.clear();
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        logger.info("Generating Employment Accessibility Document");
        CSVDocumentGenerator.generateAccessibilityCsvDocument(employmentAccessibilityDocuments, "employment", mpoDataFile, profile);
        logger.info("Generating Employment Accessibility LTS Document");
        CSVDocumentGenerator.generateLtsCsvDocument(employmentLtsDocs, "employment", mpoDataFile, profile);
        logger.info("Generating Employment Missing Points Document");
        CSVDocumentGenerator.generateMissingPointsDocument(missingPointsOfEmployment, "employment", mpoDataFile, profile);

        logger.info("Count of Points Not Found {}", missingPointsOfEmployment.size());

        employmentAccessibilityDocuments.clear();
        employmentLtsDocs.clear();
        missingPointsOfEmployment.clear();
    }

    private void performCrashAnalysis(String profile) {

        STRtree crashTree = new STRtree();

        Map<String, CrashModel> crashByLocation = new HashMap<>();

        ObjectMapper mapper = new ObjectMapper();

        try(FileInputStream geoDataStream = new FileInputStream(System.getProperty("user.dir") + File.separator + "crashes" + ".json")) {
            JsonNode rootNode = mapper.readTree(geoDataStream);

            JsonNode features = rootNode.path("features");

            for (JsonNode feature : features) {

                JsonNode geometry = feature.path("geometry");
                String type = geometry.path("type").asText();

                if (type.equals("Point")) {
                    // Access the coordinates of the point
                    JsonNode coordinates = geometry.path("coordinates");

                    double lon = coordinates.get(0).asDouble();
                    double lat = coordinates.get(1).asDouble();

                    Point point = geometryFactory.createPoint(new Coordinate(lon, lat));

                    JsonNode property = feature.path("properties");

                    crashByLocation.put(lat + "," + lon, getCrashInformation(property));

                    crashTree.insert(point.getEnvelopeInternal(), point);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        crashTree.build();

        String[] dataFiles = {"CYMPO", "FMPO", "LHMPO", "SCMPO", "SVMPO", "YMPO"};

        logger.info("Generating analysis for " + profile + " - " + dataFiles[0]);

        for(String dataFile: dataFiles) {
            computeCrashData(crashTree, crashByLocation, profile, dataFile);
        }
    }

    private void computeCrashData(STRtree crashTree, Map<String, CrashModel> crashByLocation, String profile, String mpoDataFile) {

        String gridID;

        ObjectMapper mapper = new ObjectMapper();

        List<CrashDocument> crashDataDocuments = new ArrayList<>();

        List<Point> crashTreePoints;

        List<CrashMeasure> crashMeasures = new ArrayList<>();

        List<String> missingPointsOfCrashes = new LinkedList<>();

        try(FileInputStream centroidsStream = new FileInputStream(System.getProperty("user.dir") + File.separator + "MPOCentroids"  + File.separator + mpoDataFile +".geojson")) {

            JsonNode centroidsNode = mapper.readTree(centroidsStream);

            JsonNode centroidFeatures = centroidsNode.path("features");

            for(JsonNode feature : centroidFeatures) {
                JsonNode geometry = feature.path("geometry");
                String type = geometry.path("type").asText();

                if (type.equals("Point")) {

                    JsonNode coordinates = geometry.path("coordinates");
                    double lon = coordinates.get(0).asDouble();
                    double lat = coordinates.get(1).asDouble();

                    JsonNode property = feature.path("properties");

                    gridID = property.get("GRID_ID").toString().replace("\"", " ");

                    logger.info("Grid ID {}", gridID);

                    try {

                        ArrayList<Polygon> isoline = isochroneResource.getIsochrone(lat + "," + lon, profile, 1800L, 2);

                        crashMeasures.clear();

                        for(int i = 0; i < isoline.size(); i++) {

                            crashTreePoints = crashTree.query(isoline.get(i).getEnvelopeInternal());

                            int crashTreeSize = crashTreePoints.size();

                            CrashMeasure measure = new CrashMeasure();

                            measure.setTime((i + 1) * 15);

                            if(crashTreeSize > 0) {

                                for(Point point : crashTreePoints) {

                                    GHPoint to = GHPoint.create(point);

                                    CrashModel crashModel = crashByLocation.getOrDefault(to.lat+ "," + to.lon, new CrashModel());
                                    aggregateCrashData(measure, crashModel);
                                }
                            }

                            crashMeasures.add(measure);

                            crashTreePoints.clear();

                        }

                        crashDataDocuments.add(getCrashDocument(gridID, crashMeasures));

                        if(isoline != null) {
                            isoline.clear();
                        }
                    } catch(Exception ex) {
                        missingPointsOfCrashes.add(gridID);
                        crashMeasures.clear();
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        logger.info("Generating Crash Data Document");
        CSVDocumentGenerator.generateCrashDataCsvDocument(crashDataDocuments, mpoDataFile, profile);

        logger.info("Generating Crash Missing Points Document");
        CSVDocumentGenerator.generateMissingPointsDocument(missingPointsOfCrashes, "crash", mpoDataFile, profile);

        logger.info("Count of Points Not Found {}", missingPointsOfCrashes.size());

        crashDataDocuments.clear();
        missingPointsOfCrashes.clear();
    }

    private void aggregateCrashData(CrashMeasure measure, CrashModel newModel) {
        CrashModel oldModel = measure.getCrashModel();

        oldModel.setPreAge1(oldModel.getPreAge1() + newModel.getPreAge1());
        oldModel.setPreAge2(oldModel.getPreAge2() + newModel.getPreAge2());
        oldModel.setPreAge3(oldModel.getPreAge3() + newModel.getPreAge3());
        oldModel.setPreAge4(oldModel.getPreAge4() + newModel.getPreAge4());
        oldModel.setPreAge5(oldModel.getPreAge5() + newModel.getPreAge5());

        oldModel.setPreMales(oldModel.getPreMales() + newModel.getPreMales());
        oldModel.setPreFemales(oldModel.getPreFemales() + newModel.getPreFemales());

        oldModel.setPreInjury1(oldModel.getPreInjury1() + newModel.getPreInjury1());
        oldModel.setPreInjury2(oldModel.getPreInjury2() + newModel.getPreInjury2());
        oldModel.setPreInjury3(oldModel.getPreInjury3() + newModel.getPreInjury3());
        oldModel.setPreInjury4(oldModel.getPreInjury4() + newModel.getPreInjury4());
        oldModel.setPreInjury5(oldModel.getPreInjury5() + newModel.getPreInjury5());

        oldModel.setPostAge1(oldModel.getPostAge1() + newModel.getPostAge1());
        oldModel.setPostAge2(oldModel.getPostAge2() + newModel.getPostAge2());
        oldModel.setPostAge3(oldModel.getPostAge3() + newModel.getPostAge3());
        oldModel.setPostAge4(oldModel.getPostAge4() + newModel.getPostAge4());
        oldModel.setPostAge5(oldModel.getPostAge5() + newModel.getPostAge5());

        oldModel.setPostMales(oldModel.getPostMales() + newModel.getPostMales());
        oldModel.setPostFemales(oldModel.getPostFemales() + newModel.getPostFemales());

        oldModel.setPostInjury1(oldModel.getPostInjury1() + newModel.getPostInjury1());
        oldModel.setPostInjury2(oldModel.getPostInjury2() + newModel.getPostInjury2());
        oldModel.setPostInjury3(oldModel.getPostInjury3() + newModel.getPostInjury3());
        oldModel.setPostInjury4(oldModel.getPostInjury4() + newModel.getPostInjury4());
        oldModel.setPostInjury5(oldModel.getPostInjury5() + newModel.getPostInjury5());

        measure.setCrashModel(oldModel);
    }

    private CrashModel getCrashInformation(JsonNode property) {
        CrashModel crashModel = new CrashModel();

        crashModel.setPreAge1(Integer.parseInt(property.get("pre_age_1").asText()));
        crashModel.setPreAge2(Integer.parseInt(property.get("pre_age_2").asText()));
        crashModel.setPreAge3(Integer.parseInt(property.get("pre_age_3").asText()));
        crashModel.setPreAge4(Integer.parseInt(property.get("pre_age_4").asText()));
        crashModel.setPreAge5(Integer.parseInt(property.get("pre_age_5").asText()));

        crashModel.setPreMales(Integer.parseInt(property.get("pre_sex_m").asText()));
        crashModel.setPreFemales(Integer.parseInt(property.get("pre_sex_f").asText()));

        crashModel.setPreInjury1(Integer.parseInt(property.get("pre_inj_1").asText()));
        crashModel.setPreInjury2(Integer.parseInt(property.get("pre_inj_2").asText()));
        crashModel.setPreInjury3(Integer.parseInt(property.get("pre_inj_3").asText()));
        crashModel.setPreInjury4(Integer.parseInt(property.get("pre_inj_4").asText()));
        crashModel.setPreInjury5(Integer.parseInt(property.get("pre_inj_5").asText()));


        crashModel.setPostAge1(Integer.parseInt(property.get("post_age_1").asText()));
        crashModel.setPostAge2(Integer.parseInt(property.get("post_age_2").asText()));
        crashModel.setPostAge3(Integer.parseInt(property.get("post_age_3").asText()));
        crashModel.setPostAge4(Integer.parseInt(property.get("post_age_4").asText()));
        crashModel.setPostAge5(Integer.parseInt(property.get("post_age_5").asText()));

        crashModel.setPostMales(Integer.parseInt(property.get("post_sex_m").asText()));
        crashModel.setPostFemales(Integer.parseInt(property.get("post_sex_f").asText()));

        crashModel.setPostInjury1(Integer.parseInt(property.get("post_inj_1").asText()));
        crashModel.setPostInjury2(Integer.parseInt(property.get("post_inj_2").asText()));
        crashModel.setPostInjury3(Integer.parseInt(property.get("post_inj_3").asText()));
        crashModel.setPostInjury4(Integer.parseInt(property.get("post_inj_4").asText()));
        crashModel.setPostInjury5(Integer.parseInt(property.get("post_inj_5").asText()));

        return crashModel;
    }

    private Document getDocument(GHResponse response, JsonNode fromGeoId, JsonNode toGeoId) {
        Document document = new Document();
        document.setFromGeoId(fromGeoId.toString().replace("\"", " "));
        document.setToGeoId(toGeoId.toString().replace("\"", " "));
        document.setTotalDistance(String.valueOf(response.getAll().get(0).getDistance()));
        document.setTotalTime(String.valueOf(response.getAll().get(0).getTime()));
        document.setLts1Distance(String.valueOf(response.getAll().get(0).getDistanceOfLts1Ways()));
        document.setLts2Distance(String.valueOf(response.getAll().get(0).getDistanceOfLts2Ways()));
        document.setLts3Distance(String.valueOf(response.getAll().get(0).getDistanceOfLts3Ways()));
        document.setLts4Distance(String.valueOf(response.getAll().get(0).getDistanceOfLts4Ways()));

        document.setLts1Percentage(String.valueOf(response.getAll().get(0).getLts1WaysPercentage()));
        document.setLts2Percentage(String.valueOf(response.getAll().get(0).getLts2WaysPercentage()));
        document.setLts3Percentage(String.valueOf(response.getAll().get(0).getLts3WaysPercentage()));
        document.setLts4Percentage(String.valueOf(response.getAll().get(0).getLts4WaysPercentage()));

        return document;
    }

    private AccessibilityDocument getAccessibilityDocument(String fromGeoId, List<AccessibilityMeasure> measures) {
        AccessibilityDocument document = new AccessibilityDocument();

        document.setFromGeoId(fromGeoId);

        for(AccessibilityMeasure measure: measures) {
            document.getMeasureMap().put(measure.getTime(), measure);
        }

        return document;
    }

    private CrashDocument getCrashDocument(String fromGeoId, List<CrashMeasure> measures) {
        CrashDocument document = new CrashDocument();
        document.setFromGeoId(fromGeoId);

        for(CrashMeasure measure: measures) {
            document.getMeasureMap().put(measure.getTime(), measure);
        }

        return document;
    }

    private LTSDocument getLtsDocument(String fromGeoId, List<LTSMeasure> ltsMeasures) {
        LTSDocument doc = new LTSDocument();

        doc.setFromGeoId(fromGeoId);

        for(LTSMeasure measure: ltsMeasures) {
            doc.getAccessibilityLTSmeasureMap().put(measure.getTime(), measure);
        }

        return doc;
    }

    private GHResponse getRouteAnalysis(GHRequest ghRequest) {
        return graphHopper.route(ghRequest);
    }

    private GHRequest prepareGHRequestRequestObject(String profile, GHPoint from, GHPoint to) {
        GHRequest request = new GHRequest();
        PMap profileResolverHints = new PMap();
        profileResolverHints.putObject("elevation", true);
        profileResolverHints.putObject("debug", false);
        profileResolverHints.putObject("instructions", false);
        profileResolverHints.putObject("points_encoded", true);
        profileResolverHints.putObject("has_curbsides", false);
        profileResolverHints.putObject("optimize", false);
        profileResolverHints.putObject("profile", profile);

        request.putHint("elevation", true);
        request.putHint("debug", false);
        request.putHint("instructions", false);
        request.putHint("points_encoded", true);
        request.putHint("optimize", false);

        request.addPoint(from);
        request.addPoint(to);

        RouteResource.removeLegacyParameters(request.getHints());

        request.setProfile(profileResolver.resolveProfile(profileResolverHints));

        List<String> pathDetails = Arrays.asList("road_class", "road_environment", "max_speed", "average_speed");
        request.setPathDetails(pathDetails);
        request.setSnapPreventions(Collections.singletonList("ferry"));
        request.setAlgorithm("");
        return request;
    }
}
