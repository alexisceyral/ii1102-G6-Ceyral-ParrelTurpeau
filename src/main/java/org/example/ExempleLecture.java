package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ExempleLecture {

    private String pathFile;

    // Constructeur : reçoit le chemin du fichier
    public ExempleLecture(String pathFile) {
        this.pathFile = pathFile;
    }

    // Méthode pour lire le fichier
    public void lireFichier() {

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
