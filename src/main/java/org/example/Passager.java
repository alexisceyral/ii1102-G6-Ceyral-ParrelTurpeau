package org.example;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;


public class Passager extends Personne {
    private String passeport;
    private List<Reservation> reservations = new ArrayList<>();

    public Passager(String identifiant, String nom, String adresse, String contact, String passeport) {
        super(identifiant, nom, adresse, contact);
        this.passeport = passeport;
    }

    public Reservation reserverVol(Vol vol) {
        if (vol == null) {
            throw new IllegalArgumentException("Le vol ne peut pas être nul.");
        }

        for (Reservation r : reservations) {
            if (r.getVol() == vol && r.getStatut() != StatutReservation.ANNULEE) {
                throw new IllegalStateException(getNom() + "a déjà une réservation sur ce vol.");

            }
        }
        Reservation r = new Reservation(this, vol);
        reservations.add(r);
        return r;
    }
    public void annulerReservation (Reservation reservation) {
        if (reservation == null || reservation.getPassager() != this ) {
            throw new IllegalArgumentException("Cette réservation n'appartient pas à " + getNom() + ".");
        }

        reservation.annulerReservation();
    }

    public List<Reservation> obtenirReservation(){
        return Collections.unmodifiableList(reservations);

    }
    @Override
    public  String obtenirInfos() {
        return super.obtenirInfos() + " Passeport :" +passeport + "Réservations : " + reservations.size();
    }
    public  String getPasseport() {
        return passeport;
    }

    public void setPasseport(String passeport) {
        this.passeport = passeport;
    }
}

