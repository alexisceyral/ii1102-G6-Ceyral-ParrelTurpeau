package org.example;

import java.time.LocalDate;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;


public class Main {
    public static void main(String[] args) {
        ExempleLecture lecteur = new ExempleLecture("user/test.csv");
        lecteur.lireFichier();
        ExempleEcriture ecriture = new ExempleEcriture("user/test.csv");

        Aéroport aeroport = new Aéroport();
        aeroport.affecterVol("Plateforme internationale", "Paris", "Charles de Gaulle");
        System.out.println("Aéroport : " + aeroport.getNom() + " | " + aeroport.getVille() + " | " + aeroport.getDescription());
        ecriture.ecrireFichier(aeroport.getNom() + aeroport.getVille() + aeroport.getDescription());

        aeroport.affecterVol("Hub principal", "Roissy", "CDG");
        System.out.println("Aéroport modifié : " + aeroport.getNom() + " | " + aeroport.getVille() + " | " + aeroport.getDescription());

        Aéroport.ajouter(aeroport);
        Aéroport.modifier("CDG", "Paris-Roissy", null);
        System.out.println("Aéroport via CRUD : " + Aéroport.chercher("CDG").getVille());

        Pilote pilote = new Pilote("P001", "Dupont", "12 rue des Lilas", "0600000000",
                "E001", LocalDate.of(2015, 3, 12), "ATPL-123456", 4200.5);
        Pilote.ajouter(pilote);
        System.out.println("Pilote : " + pilote.getLicense() + " | " + pilote.getHeuresDeVol());

        pilote.setLicense("ATPL-654321");
        pilote.setHeuresDeVol(4350.0);
        System.out.println("Pilote modifié : " + pilote.getLicense() + " | " + pilote.getHeuresDeVol());
        System.out.println(pilote.obtenirInfos());

        Pilote.modifier("P001", null, 4400.0);
        System.out.println("Pilote via CRUD : " + Pilote.chercher("P001").getHeuresDeVol());

        PersonnelCabine hotesse = new PersonnelCabine("C001", "Martin", "5 avenue Foch", "0611111111",
                "E002", LocalDate.of(2019, 6, 1), "Sécurité cabine");
        PersonnelCabine.ajouter(hotesse);
        System.out.println("Personnel cabine : " + hotesse.getQualification());

        hotesse.setQualification("Chef de cabine");
        System.out.println("Personnel cabine modifié : " + hotesse.getQualification());
        System.out.println(hotesse.obtenirInfos());

    }
}