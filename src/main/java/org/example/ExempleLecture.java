package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ExempleLecture {

    public static void main(String[] args) {

        String pathFile = "user/test.csv";

        try (BufferedReader reader = new BufferedReader(new FileReader(pathFile))) {

            String line;

            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture du fichier : "
                    + e.getMessage());
        }
    }
}
