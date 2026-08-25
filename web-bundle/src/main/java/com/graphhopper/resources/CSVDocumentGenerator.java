package com.graphhopper.resources;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.opencsv.CSVWriter;

public class CSVDocumentGenerator {


    public static void generateAccessibilityCsvDocument(List<AccessibilityDocument> docs, String typeOfAccessibility, String mpo, String profile) {
        String[] header = {
                "From",
                typeOfAccessibility + "_00_05_mins",
                typeOfAccessibility + "_05_10_mins",
                typeOfAccessibility + "_10_15_mins",
                typeOfAccessibility + "_15_20_mins",
                typeOfAccessibility + "_20_25_mins",
                typeOfAccessibility + "_25_30_mins",
                typeOfAccessibility + "_30_35_mins",
                typeOfAccessibility + "_35_40_mins",
                typeOfAccessibility + "_40_45_mins",
                typeOfAccessibility + "_45_50_mins",
                typeOfAccessibility + "_50_55_mins",
                typeOfAccessibility + "_55_60_mins"
        };

        try {
            FileWriter outputfile = new FileWriter(profile + "_" + mpo.toLowerCase() + "_" + typeOfAccessibility + "_accessibility_analysis.csv");
            CSVWriter writer = new CSVWriter(outputfile);

            // Write the header row
            writer.writeNext(header);

            for(AccessibilityDocument doc: docs) {
                String[] row = generateDataRow(doc);

                writer.writeNext(row);
            }

            // Close the writer
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void generateCrashDataCsvDocument(List<CrashDocument> docs, String mpo, String profile) {
        String[] header = {
                "From",
                "mins",
                "s_" + "pre_age_1",
                "s_" + "pre_age_2",
                "s_" + "pre_age_3",
                "s_" + "pre_age_4",
                "s_" + "pre_age_5",
                "s_" + "pre_sex_m",
                "s_" + "pre_sex_f",
                "s_" + "pre_inj_1",
                "s_" + "pre_inj_2",
                "s_" + "pre_inj_3",
                "s_" + "pre_inj_4",
                "s_" + "pre_inj_5",
                "s_" + "post_age_1",
                "s_" + "post_age_2",
                "s_" + "post_age_3",
                "s_" + "post_age_4",
                "s_" + "post_age_5",
                "s_" + "post_sex_m",
                "s_" + "post_sex_f",
                "s_" + "post_inj_1",
                "s_" + "post_inj_2",
                "s_" + "post_inj_3",
                "s_" + "post_inj_4",
                "s_" + "post_inj_5",
        };

        try {
            FileWriter outputfile = new FileWriter(profile + "_" + mpo.toLowerCase()  + "_crash_analysis.csv");
            CSVWriter writer = new CSVWriter(outputfile);

            // Write the header row
            writer.writeNext(header);

            for(CrashDocument doc: docs) {

                for (int i = 0; i < 2; i++) {
                    int minutes = (i + 1) * 15;
                    CrashMeasure measure = doc.getMeasureMap().get(minutes);

                    String[] row = generateCrashDataRow(doc.getFromGeoId(), minutes, measure.getCrashModel());

                    writer.writeNext(row);
                }
            }
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String[] generateCrashDataRow(String geoId, int time, CrashModel model) {
        String[] row = new String[26];
        row[0] = geoId;
        row[1] = String.valueOf(time);

        row[2] = String.valueOf(model.getPreAge1());
        row[3] = String.valueOf(model.getPreAge2());
        row[4] = String.valueOf(model.getPreAge3());
        row[5] = String.valueOf(model.getPreAge4());
        row[6] = String.valueOf(model.getPreAge5());

        row[7] = String.valueOf(model.getPreMales());
        row[8] = String.valueOf(model.getPreFemales());

        row[9] = String.valueOf(model.getPreInjury1());
        row[10] = String.valueOf(model.getPreInjury2());
        row[11] = String.valueOf(model.getPreInjury3());
        row[12] = String.valueOf(model.getPreInjury4());
        row[13] = String.valueOf(model.getPreInjury5());


        row[14] = String.valueOf(model.getPostAge1());
        row[15] = String.valueOf(model.getPostAge2());
        row[16] = String.valueOf(model.getPostAge3());
        row[17] = String.valueOf(model.getPostAge4());
        row[18] = String.valueOf(model.getPostAge5());

        row[19] = String.valueOf(model.getPostMales());
        row[20] = String.valueOf(model.getPostFemales());

        row[21] = String.valueOf(model.getPostInjury1());
        row[22] = String.valueOf(model.getPostInjury2());
        row[23] = String.valueOf(model.getPostInjury3());
        row[24] = String.valueOf(model.getPostInjury4());
        row[25] = String.valueOf(model.getPostInjury5());

        return row;
    }

    private static String[] generateDataRow(AccessibilityDocument doc) {
        String[] row = new String[13];
        row[0] = doc.getFromGeoId();

        for (int i = 0; i < 12; i++) {
            int minutes = (i + 1) * 5;
            AccessibilityMeasure measure = doc.getMeasureMap().get(minutes);
            row[i + 1] = String.valueOf(measure.getAccessibilityCounter());
        }

        return row;
    }

    public static void generateLtsCsvDocument(List<LTSDocument> docs, String typeOfAccessibility, String mpo, String profile) {
        String[] header = {
                "From",
                typeOfAccessibility + "_00_05_mins_lts1_dist", typeOfAccessibility + "_00_05_mins_lts1%", typeOfAccessibility + "_00_05_mins_lts2_dist", typeOfAccessibility + "_00_05_mins_lts2%", typeOfAccessibility + "_00_05_mins_lts3_dist", typeOfAccessibility + "_00_05_mins_lts3%", typeOfAccessibility + "_00_05_mins_lts4_dist", typeOfAccessibility + "_00_05_mins_lts4%",
                typeOfAccessibility + "_05_10_mins_lts1_dist", typeOfAccessibility + "_05_10_mins_lts1%", typeOfAccessibility + "_05_10_mins_lts2_dist", typeOfAccessibility + "_05_10_mins_lts2%", typeOfAccessibility + "_05_10_mins_lts3_dist", typeOfAccessibility + "_05_10_mins_lts3%", typeOfAccessibility + "_05_10_mins_lts4_dist", typeOfAccessibility + "_05_10_mins_lts4%",
                typeOfAccessibility + "_10_15_mins_lts1_dist", typeOfAccessibility + "_10_15_mins_lts1%", typeOfAccessibility + "_10_15_mins_lts2_dist", typeOfAccessibility + "_10_15_mins_lts2%", typeOfAccessibility + "_10_15_mins_lts3_dist", typeOfAccessibility + "_10_15_mins_lts3%", typeOfAccessibility + "_10_15_mins_lts4_dist", typeOfAccessibility + "_10_15_mins_lts4%",
                typeOfAccessibility + "_15_20_mins_lts1_dist", typeOfAccessibility + "_15_20_mins_lts1%", typeOfAccessibility + "_15_20_mins_lts2_dist", typeOfAccessibility + "_15_20_mins_lts2%", typeOfAccessibility + "_15_20_mins_lts3_dist", typeOfAccessibility + "_15_20_mins_lts3%", typeOfAccessibility + "_15_20_mins_lts4_dist", typeOfAccessibility + "_15_20_mins_lts4%",
                typeOfAccessibility + "_20_25_mins_lts1_dist", typeOfAccessibility + "_20_25_mins_lts1%", typeOfAccessibility + "_20_25_mins_lts2_dist", typeOfAccessibility + "_20_25_mins_lts2%", typeOfAccessibility + "_20_25_mins_lts3_dist", typeOfAccessibility + "_20_25_mins_lts3%", typeOfAccessibility + "_20_25_mins_lts4_dist", typeOfAccessibility + "_20_25_mins_lts4%",
                typeOfAccessibility + "_25_30_mins_lts1_dist", typeOfAccessibility + "_25_30_mins_lts1%", typeOfAccessibility + "_25_30_mins_lts2_dist", typeOfAccessibility + "_25_30_mins_lts2%", typeOfAccessibility + "_25_30_mins_lts3_dist", typeOfAccessibility + "_25_30_mins_lts3%", typeOfAccessibility + "_25_30_mins_lts4_dist", typeOfAccessibility + "_25_30_mins_lts4%",
                typeOfAccessibility + "_30_35_mins_lts1_dist", typeOfAccessibility + "_30_35_mins_lts1%", typeOfAccessibility + "_30_35_mins_lts2_dist", typeOfAccessibility + "_30_35_mins_lts2%", typeOfAccessibility + "_30_35_mins_lts3_dist", typeOfAccessibility + "_30_35_mins_lts3%", typeOfAccessibility + "_30_35_mins_lts4_dist", typeOfAccessibility + "_30_35_mins_lts4%",
                typeOfAccessibility + "_35_40_mins_lts1_dist", typeOfAccessibility + "_35_40_mins_lts1%", typeOfAccessibility + "_35_40_mins_lts2_dist", typeOfAccessibility + "_35_40_mins_lts2%", typeOfAccessibility + "_35_40_mins_lts3_dist", typeOfAccessibility + "_35_40_mins_lts3%", typeOfAccessibility + "_35_40_mins_lts4_dist", typeOfAccessibility + "_35_40_mins_lts4%",
                typeOfAccessibility + "_40_45_mins_lts1_dist", typeOfAccessibility + "_40_45_mins_lts1%", typeOfAccessibility + "_40_45_mins_lts2_dist", typeOfAccessibility + "_40_45_mins_lts2%", typeOfAccessibility + "_40_45_mins_lts3_dist", typeOfAccessibility + "_40_45_mins_lts3%", typeOfAccessibility + "_40_45_mins_lts4_dist", typeOfAccessibility + "_40_45_mins_lts4%",
                typeOfAccessibility + "_45_50_mins_lts1_dist", typeOfAccessibility + "_45_50_mins_lts1%", typeOfAccessibility + "_45_50_mins_lts2_dist", typeOfAccessibility + "_45_50_mins_lts2%", typeOfAccessibility + "_45_50_mins_lts3_dist", typeOfAccessibility + "_45_50_mins_lts3%", typeOfAccessibility + "_45_50_mins_lts4_dist", typeOfAccessibility + "_45_50_mins_lts4%",
                typeOfAccessibility + "_50_55_mins_lts1_dist", typeOfAccessibility + "_50_55_mins_lts1%", typeOfAccessibility + "_50_55_mins_lts2_dist", typeOfAccessibility + "_50_55_mins_lts2%", typeOfAccessibility + "_50_55_mins_lts3_dist", typeOfAccessibility + "_50_55_mins_lts3%", typeOfAccessibility + "_50_55_mins_lts4_dist", typeOfAccessibility + "_50_55_mins_lts4%",
                typeOfAccessibility + "_55_60_mins_lts1_dist", typeOfAccessibility + "_55_60_mins_lts1%", typeOfAccessibility + "_55_60_mins_lts2_dist", typeOfAccessibility + "_55_60_mins_lts2%", typeOfAccessibility + "_55_60_mins_lts3_dist", typeOfAccessibility + "_55_60_mins_lts3%", typeOfAccessibility + "_55_60_mins_lts4_dist", typeOfAccessibility + "_55_60_mins_lts4%",
        };


        LTSMeasure schoolMeasure;

        try {
            FileWriter outputfile = new FileWriter(profile + "_" + mpo.toLowerCase() + "_" + typeOfAccessibility + "_lts_accessibility_analysis.csv");
            CSVWriter writer = new CSVWriter(outputfile);

            // Write the header row
            writer.writeNext(header);

            // Write the data rows
            List<String> row = new ArrayList<>(100);


            for(LTSDocument doc: docs) {
                row.add(doc.getFromGeoId());

                for (int i = 0; i < 12; i++) {
                    schoolMeasure = doc.getAccessibilityLTSmeasureMap().get((i + 1) * 5);

                    String[] schoolData = {
                            schoolMeasure.getLts1Distance(), schoolMeasure.getLts1Percentage(),
                            schoolMeasure.getLts2Distance(), schoolMeasure.getLts2Percentage(),
                            schoolMeasure.getLts3Distance(), schoolMeasure.getLts3Percentage(),
                            schoolMeasure.getLts4Distance(), schoolMeasure.getLts4Percentage(),
                    };

                    row.addAll(Arrays.asList(schoolData));
                }

                writer.writeNext(row.toArray(new String[row.size()]));
                row.clear();
            }

            // Close the writer
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void generateMissingPointsDocument(List<String> pointsNotFoundList, String typeOfAccessibility, String mpo, String profile) {
        String filePath = profile + "_" + mpo.toLowerCase() + "_" + typeOfAccessibility + "_missing_points";

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (String line : pointsNotFoundList) {
                writer.println(line);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

//    public static void generateAccessibilityCsvDocument(List<AccessibilityDocument> docs, String ) {
//        String[] header = {
//                "From",
//                "schools_00_05_mins", "grocery_00_05_mins",
//                "schools_05_10_mins", "grocery_05_10_mins",
//                "schools_10_15_mins", "grocery_10_15_mins",
//                "schools_15_20_mins", "grocery_15_20_mins",
//                "schools_20_25_mins", "grocery_20_25_mins",
//                "schools_25_30_mins", "grocery_25_30_mins",
//                "schools_30_35_mins", "grocery_30_35_mins",
//                "schools_35_40_mins", "grocery_35_40_mins",
//                "schools_40_45_mins", "grocery_40_45_mins",
//                "schools_45_50_mins", "grocery_45_50_mins",
//                "schools_50_55_mins", "grocery_50_55_mins",
//                "schools_55_60_mins", "grocery_55_60_mins",
//        };
//
//        try {
//            FileWriter outputfile = new FileWriter("Phoenix_Accessibility_Analysis.csv");
//            CSVWriter writer = new CSVWriter(outputfile);
//
//            // Write the header row
//            writer.writeNext(header);
//
//            // Write the data rows
//            List<String> row = new ArrayList<>();
//
//            for(AccessibilityDocument doc: docs) {
//                row.add(doc.getFromGeoId());
//                for (int i = 0; i < 12; i++) {
//                    AccessibilityMeasure measure = doc.getMeasureMap().get((i + 1) * 5);
//                    row.add(String.valueOf(measure.getNumberOfSchools()));
//                    row.add(String.valueOf(measure.getNumberOfGroceries()));
//                }
//                writer.writeNext(row.toArray(new String[row.size()]));
//                row.clear();
//            }
//
//            // Close the writer
//            writer.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }

//    public static void generateLtsCsvDocument(List<LTSDocument> docs, String type) {
//        String[] header = {
//                "From",
//                "schools_00_05_mins_lts1_dist", "schools_00_05_mins_lts1%", "schools_00_05_mins_lts2_dist", "schools_00_05_mins_lts2%", "schools_00_05_mins_lts3_dist", "schools_00_05_mins_lts3%", "schools_00_05_mins_lts4_dist", "schools_00_05_mins_lts4%",
//                "grocery_00_05_mins_lts1_dist", "grocery_00_05_mins_lts1%", "grocery_00_05_mins_lts2_dist", "grocery_00_05_mins_lts2%", "grocery_00_05_mins_lts3_dist", "grocery_00_05_mins_lts3%", "grocery_00_05_mins_lts4_dist", "grocery_00_05_mins_lts4%",
//                "schools_05_10_mins_lts1_dist", "schools_05_10_mins_lts1%", "schools_05_10_mins_lts2_dist", "schools_05_10_mins_lts2%", "schools_05_10_mins_lts3_dist", "schools_05_10_mins_lts3%", "schools_05_10_mins_lts4_dist", "schools_05_10_mins_lts4%",
//                "grocery_05_10_mins_lts1_dist", "grocery_05_10_mins_lts1%", "grocery_05_10_mins_lts2_dist", "grocery_05_10_mins_lts2%", "grocery_05_10_mins_lts3_dist", "grocery_05_10_mins_lts3%", "grocery_05_10_mins_lts4_dist", "grocery_05_10_mins_lts4%",
//                "schools_10_15_mins_lts1_dist", "schools_10_15_mins_lts1%", "schools_10_15_mins_lts2_dist", "schools_10_15_mins_lts2%", "schools_10_15_mins_lts3_dist", "schools_10_15_mins_lts3%", "schools_10_15_mins_lts4_dist", "schools_10_15_mins_lts4%",
//                "grocery_10_15_mins_lts1_dist", "grocery_10_15_mins_lts1%", "grocery_10_15_mins_lts2_dist", "grocery_10_15_mins_lts2%", "grocery_10_15_mins_lts3_dist", "grocery_10_15_mins_lts3%", "grocery_10_15_mins_lts4_dist", "grocery_10_15_mins_lts4%",
//                "schools_15_20_mins_lts1_dist", "schools_15_20_mins_lts1%", "schools_15_20_mins_lts2_dist", "schools_15_20_mins_lts2%", "schools_15_20_mins_lts3_dist", "schools_15_20_mins_lts3%", "schools_15_20_mins_lts4_dist", "schools_15_20_mins_lts4%",
//                "grocery_15_20_mins_lts1_dist", "grocery_15_20_mins_lts1%", "grocery_15_20_mins_lts2_dist", "grocery_15_20_mins_lts2%", "grocery_15_20_mins_lts3_dist", "grocery_15_20_mins_lts3%", "grocery_15_20_mins_lts4_dist", "grocery_15_20_mins_lts4%",
//                "schools_20_25_mins_lts1_dist", "schools_20_25_mins_lts1%", "schools_20_25_mins_lts2_dist", "schools_20_25_mins_lts2%", "schools_20_25_mins_lts3_dist", "schools_20_25_mins_lts3%", "schools_20_25_mins_lts4_dist", "schools_20_25_mins_lts4%",
//                "grocery_20_25_mins_lts1_dist", "grocery_20_25_mins_lts1%", "grocery_20_25_mins_lts2_dist", "grocery_20_25_mins_lts2%", "grocery_20_25_mins_lts3_dist", "grocery_20_25_mins_lts3%", "grocery_20_25_mins_lts4_dist", "grocery_20_25_mins_lts4%",
//                "schools_25_30_mins_lts1_dist", "schools_25_30_mins_lts1%", "schools_25_30_mins_lts2_dist", "schools_25_30_mins_lts2%", "schools_25_30_mins_lts3_dist", "schools_25_30_mins_lts3%", "schools_25_30_mins_lts4_dist", "schools_25_30_mins_lts4%",
//                "grocery_25_30_mins_lts1_dist", "grocery_25_30_mins_lts1%", "grocery_25_30_mins_lts2_dist", "grocery_25_30_mins_lts2%", "grocery_25_30_mins_lts3_dist", "grocery_25_30_mins_lts3%", "grocery_25_30_mins_lts4_dist", "grocery_25_30_mins_lts4%",
//                "schools_30_35_mins_lts1_dist", "schools_30_35_mins_lts1%", "schools_30_35_mins_lts2_dist", "schools_30_35_mins_lts2%", "schools_30_35_mins_lts3_dist", "schools_30_35_mins_lts3%", "schools_30_35_mins_lts4_dist", "schools_30_35_mins_lts4%",
//                "grocery_30_35_mins_lts1_dist", "grocery_30_35_mins_lts1%", "grocery_30_35_mins_lts2_dist", "grocery_30_35_mins_lts2%", "grocery_30_35_mins_lts3_dist", "grocery_30_35_mins_lts3%", "grocery_30_35_mins_lts4_dist", "grocery_30_35_mins_lts4%",
//                "schools_35_40_mins_lts1_dist", "schools_35_40_mins_lts1%", "schools_35_40_mins_lts2_dist", "schools_35_40_mins_lts2%", "schools_35_40_mins_lts3_dist", "schools_35_40_mins_lts3%", "schools_35_40_mins_lts4_dist", "schools_35_40_mins_lts4%",
//                "grocery_35_40_mins_lts1_dist", "grocery_35_40_mins_lts1%", "grocery_35_40_mins_lts2_dist", "grocery_35_40_mins_lts2%", "grocery_35_40_mins_lts3_dist", "grocery_35_40_mins_lts3%", "grocery_35_40_mins_lts4_dist", "grocery_35_40_mins_lts4%",
//                "schools_40_45_mins_lts1_dist", "schools_40_45_mins_lts1%", "schools_40_45_mins_lts2_dist", "schools_40_45_mins_lts2%", "schools_40_45_mins_lts3_dist", "schools_40_45_mins_lts3%", "schools_40_45_mins_lts4_dist", "schools_40_45_mins_lts4%",
//                "grocery_40_45_mins_lts1_dist", "grocery_40_45_mins_lts1%", "grocery_40_45_mins_lts2_dist", "grocery_40_45_mins_lts2%", "grocery_40_45_mins_lts3_dist", "grocery_40_45_mins_lts3%", "grocery_40_45_mins_lts4_dist", "grocery_40_45_mins_lts4%",
//                "schools_45_50_mins_lts1_dist", "schools_45_50_mins_lts1%", "schools_45_50_mins_lts2_dist", "schools_45_50_mins_lts2%", "schools_45_50_mins_lts3_dist", "schools_45_50_mins_lts3%", "schools_45_50_mins_lts4_dist", "schools_45_50_mins_lts4%",
//                "grocery_45_50_mins_lts1_dist", "grocery_45_50_mins_lts1%", "grocery_45_50_mins_lts2_dist", "grocery_45_50_mins_lts2%", "grocery_45_50_mins_lts3_dist", "grocery_45_50_mins_lts3%", "grocery_45_50_mins_lts4_dist", "grocery_45_50_mins_lts4%",
//                "schools_50_55_mins_lts1_dist", "schools_50_55_mins_lts1%", "schools_50_55_mins_lts2_dist", "schools_50_55_mins_lts2%", "schools_50_55_mins_lts3_dist", "schools_50_55_mins_lts3%", "schools_50_55_mins_lts4_dist", "schools_50_55_mins_lts4%",
//                "grocery_50_55_mins_lts1_dist", "grocery_50_55_mins_lts1%", "grocery_50_55_mins_lts2_dist", "grocery_50_55_mins_lts2%", "grocery_50_55_mins_lts3_dist", "grocery_50_55_mins_lts3%", "grocery_50_55_mins_lts4_dist", "grocery_50_55_mins_lts4%",
//                "schools_55_60_mins_lts1_dist", "schools_55_60_mins_lts1%", "schools_55_60_mins_lts2_dist", "schools_55_60_mins_lts2%", "schools_55_60_mins_lts3_dist", "schools_55_60_mins_lts3%", "schools_55_60_mins_lts4_dist", "schools_55_60_mins_lts4%",
//                "grocery_55_60_mins_lts1_dist", "grocery_55_60_mins_lts1%", "grocery_55_60_mins_lts2_dist", "grocery_55_60_mins_lts2%", "grocery_55_60_mins_lts3_dist", "grocery_55_60_mins_lts3%", "grocery_55_60_mins_lts4_dist", "grocery_55_60_mins_lts4%",
//        };
//
//
//        LTSMeasure schoolMeasure;
//        LTSMeasure groceryMeasure;
//
//        try {
//            FileWriter outputfile = new FileWriter("Phoenix_LTS_Accessibility_Analysis.csv");
//            CSVWriter writer = new CSVWriter(outputfile);
//
//            // Write the header row
//            writer.writeNext(header);
//
//            // Write the data rows
//            List<String> row = new ArrayList<>();
//
//            for(LTSDocument doc: docs) {
//                row.add(doc.getFromGeoId());
//                for (int i = 0; i < 12; i++) {
//                    schoolMeasure = doc.getschoolLTSmeasureMap().get((i + 1) * 5);
//                    groceryMeasure = doc.getgroceryLTSmeasureMap().get((i + 1) * 5);
//
//                    String[] schoolData = {
//                            schoolMeasure.getLts1Distance(), schoolMeasure.getLts1Percentage(),
//                            schoolMeasure.getLts2Distance(), schoolMeasure.getLts2Percentage(),
//                            schoolMeasure.getLts3Distance(), schoolMeasure.getLts3Percentage(),
//                            schoolMeasure.getLts4Distance(), schoolMeasure.getLts4Percentage(),
//                    };
//
//                    row.addAll(Arrays.asList(schoolData));
//
//                    String[] groceryData = {
//                            groceryMeasure.getLts1Distance(), groceryMeasure.getLts1Percentage(),
//                            groceryMeasure.getLts2Distance(), groceryMeasure.getLts2Percentage(),
//                            groceryMeasure.getLts3Distance(), groceryMeasure.getLts3Percentage(),
//                            groceryMeasure.getLts4Distance(), groceryMeasure.getLts4Percentage(),
//                    };
//
//                    row.addAll(Arrays.asList(groceryData));
//
//                }
//
//                writer.writeNext(row.toArray(new String[row.size()]));
//                row.clear();
//            }
//
//            // Close the writer
//            writer.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }


    public static void main(String[] args) {

    }
}
