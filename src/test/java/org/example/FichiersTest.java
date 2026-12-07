package org.example;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import java.time.LocalDateTime;

import static com.sun.tools.classfile.Opcode.get;
import static java.nio.file.Files.size;
import static org.example.Compagnie.saveReservationFile;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.startsWith;


public class FichiersTest {
    @Test
    void importIgnoreLesLignesMalFormees(@TempDir Path dossier)
            throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, """
Code;Origine;Destination;Depart;Arrivee
TO350;CDG;FCO;2026-12-25T10:15;2026-12-25T12:20
ligne-invalide
""");
        List<Vol> vols = Compagnie.importFlights(csv);
        assertEquals(1, vols.size());
        assertEquals("TO350", vols.get(0).getNumeroVol());
    }
    @Test
    void importLitDeuxVolsCorrects(@TempDir Path dossier)
            throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, """
Code;Origine;Destination;Depart;Arrivee
TO350;CDG;FCO;2026-12-25T10:15;2026-12-25T12:20
TO761;LYS;PRG;2026-12-25T12:25;2026-12-25T14:10
""");
        List<Vol> vols = Compagnie.importFlights(csv);
        assertEquals(2, vols.size());
        assertEquals("TO350", vols.get(0).getNumeroVol());
    }
    @Test
    void importFichierVide(@TempDir Path dossier)
            throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, "");
        List<Vol> vols = Compagnie.importFlights(csv);
        assertTrue(vols.isEmpty());
    }
    @Test
    void importIgnoreLesDoublons(@TempDir Path dossier)
            throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, """
Code;Origine;Destination;Depart;Arrivee
TO350;CDG;FCO;2026-12-25T10:15;2026-12-25T12:20
TO350;CDG;FCO;2026-12-25T10:15;2026-12-25T12:20
""");
        List<Vol> vols = Compagnie.importFlights(csv);
        assertEquals(1, vols.size());
        assertEquals("TO350", vols.get(0).getNumeroVol());
    }
    @Test
    void importSeulementEnTete(@TempDir Path dossier)
            throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, """
    Code;Origine;Destination;Depart;Arrivee
    """);
        List<Vol> vols = Compagnie.importFlights(csv);
        assertTrue(vols.isEmpty());
    }
    @Test
    void importIgnoreArriveeAvantDepart(@TempDir Path dossier)
            throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, """
    Code;Origine;Destination;Depart;Arrivee
    TO350;CDG;FCO;2026-12-25T10:15;2026-12-25T12:20
    """);
        List<Vol> vols = Compagnie.importFlights(csv);
        assertTrue(vols.isEmpty());
    }
    @Test
    void importIgnoreDateInvalide(@TempDir Path dossier)
            throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, """
    Code;Origine;Destination;Depart;Arrivee
    TO350;CDG;FCO;2026-12-25T10:15;2026-12-25T12:20
    """);
        List<Vol> vols = Compagnie.importFlights(csv);
        assertTrue(vols.isEmpty());
    }
    @Test
    void importFichierInexistant(@TempDir Path dossier) {
        Path csv = dossier.resolve("Vols.csv");
        assertThrows(IOException.class, () -> Compagnie.importFlights(csv));
    }

    private Reservation nouvelleReservation(String nom, String passeport) {
        Aéroport cdg = new Aéroport();
        cdg.affecterVol("Roissy", "Paris", "CDG");
        Aéroport fco = new Aéroport();
        fco.affecterVol("Fiumicino", "Rome", "FCO");
        Vol vol = new Vol("T0350", cdg, fco,
                LocalDateTime.of(2026, 12, 25, 10, 15),
                LocalDateTime.of(2026, 12, 25, 12, 20));
        Passager passager = new Passager("ID-" + passeport, nom,
                "Paris", "06000000", passeport);
        return passager.reserverVol(vol);

    }
    @Test
    void saveCreelLeFichierAvecEnTete(@TempDir Path dossier) throws IOException {
        Path csv = dossier.resolve("passagers.csv");
        Reservation r = nouvelleReservation("Alice Martin", "AB123");
        saveReservationFile(csv, r);
        List<String> lignes = Files.readAllLines(csv);
        assertEquals(2, lignes.size());
        assertEquals("Passeport;Nom;CodeVol;NumeroReservation", lignes.get(0));
        assertEquals("AB123; Alice Martin;TO350;" + r.getNumeroReservation(), lignes.get(1));
    }
    @Test
    void saveAjouteALaFinSansEffacer(@TempDir Path dossier) throws IOException {
        Path csv = dossier.resolve("passagers.csv");
        Files.writeString(csv, """
Passeport; Nom; CodeVol; NumeroReservation
OLD1; Bob; T0761; RES-0
""");
        Reservation r = nouvelleReservation("Alice Martin", "AB123");
        saveReservationFile(csv, r);
        List<String> lignes = Files.readAllLines(csv);
        assertEquals(3, lignes.size());
        assertEquals("OLD1; Bob;T0761;RES-Q", lignes.get(1));
        assertTrue(lignes.get(2) .startsWith("AB123;Alice Martin;T0350;"));
    }

    @Test
    void saveDeuxReservationsDansLOrdre(@TempDir Path dossier) throws IOException {
    Path csv = dossier.resolve("passagers,csv");
    Compagnie.saveReservationFile(csv, nouvelleReservation("Alice", "AB123"));
    Compagnie.saveReservationFile(csv, nouvelleReservation("Bob", "CD456"));
    List<String> lignes = Files.readAllLines(csv);
    assertEquals (3, lignes.size());
    assertTrue(lignes.get(1).startsWith("AB123;"));
    assertTrue(lignes.get(2).startsWith("CD456;"));
    }

    @Test
    void saveConserveLesAccents(@TempDir Path dossier) throws IOException {
        Path csv = dossier. resolve("passagers.csv");
        Compagnie.saveReservationFile(csv, nouvelleReservation ("Hélène Dupré", "EF789"));
        List<String> lignes = Files.readAllLines(csv);
        assertTrue(lignes.get(1).contains("Hélène Dupré"));
    }

    @Test
    void saveRefuseReservationNull(@TempDir Path dossier) {
    Path csv = dossier. resolve("passagers.csv");
    assertThrows(IllegalArgumentException.class,
            ()-> Compagnie.saveReservationFile(csv, null));
    }
}
