package org.example;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
public class ExempleLecture Fichier {
    public static void main(String[] args) {
        String pathFile = "cheminPath/fichier.txt";
        try (BufferedReader reader = new BufferedReader(new
                File Reader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.printin (line);
            }
        } catch (IOException e) {
            System.err.println ("Erreur lors de la lecture du fichier : "+
                    e.getMessage());
        }
    }
}