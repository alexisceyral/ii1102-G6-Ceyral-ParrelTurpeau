package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ExempleEcriture {

    private String pathFile;

    // Constructeur
    public ExempleEcriture(String pathFile) {
        this.pathFile = pathFile;
    }

    // Méthode pour écrire dans le fichier
    public void ecrireFichier(String contenu) {

        try (java.io.BufferedWriter writer =
                     new java.io.BufferedWriter(
                             new java.io.FileWriter(pathFile))) {

            writer.write(contenu);
            writer.newLine();

        } catch (IOException e) {
            System.err.println("Erreur lors de l'écriture du fichier : "
                    + e.getMessage());
        }
    }
}
