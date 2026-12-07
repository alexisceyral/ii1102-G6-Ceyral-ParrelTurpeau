
package org.example;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExempleEcriture {

    private String pathFile;

    // Constructeur
    public ExempleEcriture(String pathFile) {
        this.pathFile = pathFile;
    }

    // Méthode pour écrire dans le fichier
    public void ecrireFichier(String contenu) {

        try (java.io.BufferedWriter writer = Files.newBufferedWriter(Path.of(pathFile),StandardCharsets.UTF_8)){

            writer.write(contenu);
            writer.newLine();

        } catch (IOException e) {
            System.err.println("Erreur lors de l'écriture du fichier : "
                    + e.getMessage());
        }
    }
}
