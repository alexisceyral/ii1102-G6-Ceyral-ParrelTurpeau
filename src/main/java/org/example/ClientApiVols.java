package org.example;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ClientApiVols {

    public record AeroportJson(String nom, String ville, String description) {}

    public record AvionJson(String immatriculation, String modele, String capacite) {}

    public record VolJson(String numeroVol, AeroportJson origine, AeroportJson destination,
                          LocalDateTime depart, LocalDateTime arrivee, String etat, AvionJson avion) {}

    public record ReponseVols(List<VolJson> vols) {}

    private final String urlBase;
    ///private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final HttpClient client;
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ClientApiVols(String urlBase) {
        this(urlBase, HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build());
    }

    public ClientApiVols(String urlBase, HttpClient client) {
        this.urlBase = urlBase;
        this.client = client;
    }

    public List<Vol> chargerVols() {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(urlBase + "/vols.json"))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json")
                .GET()
                .build();
        try {
            HttpResponse<String> reponse = client.send(requete, HttpResponse.BodyHandlers.ofString());
            int code = reponse.statusCode();
            if (code == 404) {
                throw new ErreurApi("Ressource introuvable (404) : " + requete.uri());
            }
            if (code != 200) {
                throw new ErreurApi("Réponse inattendue du serveur : " + code);
            }
            ReponseVols donnees = mapper.readValue(reponse.body(), ReponseVols.class);
            if (donnees == null || donnees.vols() == null) {
                throw new ErreurApi("La réponse ne contient pas de liste de vols.");
            }
            return convertir(donnees.vols());
        } catch (JsonProcessingException e) {
            throw new ErreurApi("JSON invalide : " + e.getOriginalMessage(), e);
        } catch (IOException e) {
            throw new ErreurApi("Serveur injoignable : " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ErreurApi("Requête interrompue.", e);
        }
    }

    private List<Vol> convertir(List<VolJson> volsJson) {
        List<Vol> resultat = new ArrayList<>();
        for (VolJson v : volsJson) {
            if (v.numeroVol() == null || v.origine() == null || v.destination() == null
                    || v.depart() == null || v.arrivee() == null) {
                throw new ErreurApi("Vol incomplet dans la réponse : " + v.numeroVol());
            }
            Aéroport origine = obtenirAeroport(v.origine());
            Aéroport destination = obtenirAeroport(v.destination());
            Vol vol = new Vol(v.numeroVol(), origine, destination, v.depart(), v.arrivee());
            if (!Vol.ajouter(vol)) {
                continue;
            }
            origine.affecterVol(vol);
            destination.affecterVol(vol);
            if (v.avion() != null) {
                try {
                    vol.planifierVol(obtenirAvion(v.avion()), v.depart(), v.arrivee());
                } catch (IllegalStateException e) {
                    System.err.println("Avion ignoré pour " + v.numeroVol() + " : " + e.getMessage());
                }
            }
            if ("ANNULE".equals(v.etat())) {
                vol.annulerVol();
            }
            resultat.add(vol);
        }
        return resultat;
    }

    private Aéroport obtenirAeroport(AeroportJson json) {
        Aéroport existant = Aéroport.chercher(json.nom());
        if (existant != null) {
            return existant;
        }
        Aéroport nouveau = new Aéroport();
        nouveau.affecterVol(json.description(), json.ville(), json.nom());
        Aéroport.ajouter(nouveau);
        return nouveau;
    }

    private Avion obtenirAvion(AvionJson json) {
        Avion existant = Avion.chercher(json.immatriculation());
        if (existant != null) {
            return existant;
        }
        Avion nouveau = new Avion(json.immatriculation(), json.modele(), json.capacite());
        Avion.ajouter(nouveau);
        return nouveau;
    }

}
