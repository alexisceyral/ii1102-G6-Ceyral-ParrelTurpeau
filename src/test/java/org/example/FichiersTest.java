package org.example;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;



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

}
