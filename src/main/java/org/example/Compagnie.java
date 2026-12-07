package org.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Compagnie {

    private static final String SEPARATEUR = ";";
    private static final String EN_TETE_PASSAGERS = "Passeport;Nom;CodeVol;NumeroReservation";

    // ===================== LECTURE : Vols.csv =====================
    // Format : Code;Origine;Destination;Depart;Arrivee
    // Exemple : TO350;CDG;FCO;2026-12-25T10:15;2026-12-25T12:20

    /**
     * Lit le fichier des vols et renvoie la liste des vols valides.
     * La première ligne (en-tête) est ignorée, les lignes invalides aussi,
     * et un code de vol déjà lu n'est gardé qu'une fois.
     *
     * @throws IOException si le fichier n'existe pas ou ne peut pas être lu
     */
    public static List<Vol> importFlights(Path fichier) throws IOException {
        List<Vol> vols = new ArrayList<>();
        Set<String> codesDejaLus = new HashSet<>();

        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            lecteur.readLine(); // on saute la ligne d'en-tête
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                Vol vol = lireVol(ligne);
                // add() renvoie false si le code est déjà dans l'ensemble : doublon ignoré
                if (vol != null && codesDejaLus.add(vol.getNumeroVol())) {
                    vols.add(vol);
                }
            }
        }
        return vols;
    }

    /** Transforme une ligne du CSV en Vol, ou renvoie null si la ligne est invalide. */
    private static Vol lireVol(String ligne) {
        String[] champs = ligne.trim().split(SEPARATEUR);
        if (champs.length != 5 || champs[0].isBlank()) {
            return null; // mauvais nombre de colonnes ou code vide
        }
        try {
            String code = champs[0].trim();
            Aéroport origine = trouverAeroport(champs[1].trim());
            Aéroport destination = trouverAeroport(champs[2].trim());
            LocalDateTime depart = LocalDateTime.parse(champs[3].trim());
            LocalDateTime arrivee = LocalDateTime.parse(champs[4].trim());
            // Le constructeur de Vol refuse une arrivée avant le départ (IllegalArgumentException)
            return new Vol(code, origine, destination, depart, arrivee);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            return null; // date illisible ou vol incohérent : ligne ignorée
        }
    }

    /** Réutilise l'aéroport s'il est déjà connu, sinon le crée et l'enregistre. */
    private static Aéroport trouverAeroport(String code) {
        Aéroport existant = Aéroport.chercher(code);
        if (existant != null) {
            return existant;
        }
        Aéroport nouveau = new Aéroport();
        nouveau.affecterVol("", "", code); // (description, ville, nom) : le CSV ne donne que le code
        Aéroport.ajouter(nouveau);
        return nouveau;
    }

    // ===================== ÉCRITURE : passagers.csv =====================
    // Format : Passeport;Nom;CodeVol;NumeroReservation

    /**
     * Ajoute la réservation à la fin du fichier des passagers.
     * Si le fichier n'existe pas (ou est vide), il est créé avec la ligne d'en-tête.
     * Le contenu déjà présent n'est jamais effacé.
     *
     * @throws IllegalArgumentException si la réservation est null
     * @throws IOException si le fichier ne peut pas être écrit
     */
    public static void saveReservationFile(Path fichier, Reservation reservation) throws IOException {
        if (reservation == null) {
            throw new IllegalArgumentException("La réservation ne peut pas être nulle.");
        }
        boolean fichierNeuf = Files.notExists(fichier) || Files.size(fichier) == 0;

        // CREATE : crée le fichier s'il n'existe pas ; APPEND : écrit à la fin sans effacer
        try (BufferedWriter ecrivain = Files.newBufferedWriter(fichier, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (fichierNeuf) {
                ecrivain.write(EN_TETE_PASSAGERS);
                ecrivain.newLine();
            }
            ecrivain.write(versLigneCsv(reservation));
            ecrivain.newLine();
        }
    }

    /** Construit la ligne Passeport;Nom;CodeVol;NumeroReservation. */
    private static String versLigneCsv(Reservation reservation) {
        return String.join(SEPARATEUR,
                reservation.getPassager().getPasseport(),
                reservation.getPassager().getNom(),
                reservation.getVol().getNumeroVol(),
                reservation.getNumeroReservation());
    }
}