package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExempleLecture {

    private String pathFile;

    // Constructeur : reçoit le chemin du fichier
    public ExempleLecture(String pathFile) {
        this.pathFile = pathFile;
    }

    // Méthode pour lire le fichier
    public void lireFichier() {

        try (BufferedReader reader = Files.newBufferedReader(Path.of(pathFile),StandardCharsets.UTF_8)) {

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
