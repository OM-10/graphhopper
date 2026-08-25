package com.graphhopper.resources;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class CSVFileMerger {

    public static void mergeCSVFiles(String[] inputFiles, String outputFilePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {
            for (int i = 0; i < inputFiles.length; i++) {
                try (BufferedReader reader = new BufferedReader(new FileReader(inputFiles[i]))) {
                    String line;
                    int lineNumber = 0;
                    while ((line = reader.readLine()) != null) {
                        if ((i > 0 && lineNumber == 0)) {
                            lineNumber++;
                            continue;
                        }
                        writer.write(line);
                        writer.newLine();
                        lineNumber++;
                    }
                }
            }
            System.out.println("Merged file created successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        String[] inputFiles = {
                "/home/manoj/Downloads/saf_centroid_pag_employment_lts_accessibility_analysis.csv",
                "/home/manoj/Downloads/saf_pag10_employment_lts_accessibility_analysis.csv",
        };

        String outputFilePath = "/home/manoj/missing/check/saf_pag_employment_lts_accessibility_analysis.csv";

        mergeCSVFiles(inputFiles, outputFilePath);
    }
}
