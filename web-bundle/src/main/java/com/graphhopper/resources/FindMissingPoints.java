package com.graphhopper.resources;

import java.io.*;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class FindMissingPoints {

    public static void checkDuplicates() {
        Set<String> missingPoints = new HashSet<>();
        List<String> duplicates = new LinkedList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("/home/manoj/missing/check/saf_svmpo_school_missing_points"))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                if (lineNumber == 0) {
                    lineNumber++;
                    continue;
                } else {
                    boolean status = missingPoints.add(line.split(",")[0].toString().replace("\"", " ").trim());
                    if(!status) {
                        duplicates.add(line.split(",")[0].toString().replace("\"", " ").trim());
                    }
                }
                lineNumber++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println(missingPoints.size());

        CSVDocumentGenerator.generateMissingPointsDocument(new LinkedList<>(missingPoints), "school", "svmpo", "saf");

        System.out.println(duplicates);
    }

    public static void findMissingPoints(String path1, String path2) {
        Set<String> missingPoints = new HashSet<>();
        List<String> duplicates = new LinkedList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(path1))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                if (lineNumber == 0) {
                    lineNumber++;
                    continue;
                } else {
                    missingPoints.add(line.split(",")[0].toString().replace("\"", " ").trim());
                }
                lineNumber++;
            }
            System.out.println(lineNumber);
        } catch (IOException e) {
            e.printStackTrace();
        }


        try (BufferedReader reader = new BufferedReader(new FileReader(path2))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                if (lineNumber == 0) {
                    lineNumber++;
                    continue;
                } else {
                    boolean status = missingPoints.add(line.split(",")[0].toString().replace("\"", " ").trim());
                    if(status) {
                        duplicates.add(line.split(",")[0].toString().replace("\"", " ").trim());
                    }
                }
                lineNumber++;
            }
            System.out.println(lineNumber);
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println(duplicates.size());

        CSVDocumentGenerator.generateMissingPointsDocument(new LinkedList<>(duplicates), "employment", "pag", "saf");

        System.out.println(duplicates);
    }
    public static void main(String[] args) {

//        checkDuplicates();

//        findMissingPoints("/home/manoj/missing/access/saf_pag_employment_accessibility_analysis.csv", "/home/manoj/Downloads/saf_centroid_pag_employment_lts_accessibility_analysis.csv");
//
        findMissingPoints("/home/manoj/Downloads/saf_centroid_pag_employment_lts_accessibility_analysis.csv", "/home/manoj/missing/access/saf_pag_employment_accessibility_analysis.csv");
    }
}
