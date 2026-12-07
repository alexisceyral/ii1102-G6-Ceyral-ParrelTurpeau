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
Code;Dep;Arriv;Date;Heure
TO350;Paris;Rome;25-12;10:15
ligne-invalide
""");
        List<Vol> vols = Compagnie.importFlights(csv);
        assertEquals(1, vols.size());
        assertEquals("TO350", vols.get(0).getNumeroVol());
    }
}
