package org.example;

import java.util.List;

public class MainApi {
    public static void main(String[] args) {
        ClientApiVols client = new ClientApiVols("http://localhost:8000");
        try {
            List<Vol> vols = client.chargerVols();
            System.out.println(vols.size() + " vol(s) chargé(s).");
            for (Vol vol : vols) {
                String avion = vol.getAvion() == null ? "aucun" : vol.getAvion().getImmatriculation();
                System.out.println(vol.getNumeroVol() + " | " + vol.getOrigine().getNom() + " -> "
                        + vol.getDestination().getNom() + " | " + vol.getDateHeureDepart()
                        + " -> " + vol.getDateHeureArrivee() + " | " + vol.getEtat() + " | avion : " + avion);
            }
        } catch (ErreurApi e) {
            System.err.println("Erreur API : " + e.getMessage());
        }
    }
}
