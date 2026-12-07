
package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class GestionVolsTest {

    // ==========================================
    // INITIALISATION DES TESTS
    // ==========================================

    @Mock
    private HttpClient clientMock;

    @Mock
    private HttpResponse<String> reponseMock;

    private ClientApiVols clientApi;

    @BeforeEach
    void initialiserClientApi() {
        clientApi = new ClientApiVols(
                "http://api-test.com",
                clientMock
        );
    }

    private String idUnique(String prefix) {
        return prefix + "-" + UUID.randomUUID();
    }

    private Passager nouveauPassager() {
        return new Passager(idUnique("P"), "Alice Martin",
                "10 rue des Fleurs", "0600000000", " passeport-123 ");
    }

    // ==========================================
    // TESTS PERSONNE
    // ==========================================

    @Test
    void personneAjoutRechercheModificationEtSuppression() {
        String id = idUnique("PERSONNE");
        Personne personne = new Passager(
                id, "Alice", "Paris", "0600000000", "AB123"
        );

        assertTrue(Personne.ajouter(personne));
        assertSame(personne, Personne.chercher(id));

        assertTrue(Personne.modifier(
                id, "Alice Dupont", "Lyon", "0611111111"
        ));

        assertTrue(personne.obtenirInfos().contains("Alice Dupont"));
        assertTrue(personne.obtenirInfos().contains("Lyon"));

        assertTrue(Personne.supprimer(id));
        assertNull(Personne.chercher(id));
        assertFalse(Personne.supprimer(id));
    }

    @Test
    void registrePersonneRefuseNullEtIdentifiantDuplique() {
        String id = idUnique("DOUBLON");

        Personne personne = new Passager(
                id, "Alice", "Paris", "0600000000", "AB123"
        );

        assertFalse(Personne.ajouter(null));
        assertTrue(Personne.ajouter(personne));

        assertFalse(Personne.ajouter(
                new Passager(id, "Bob", "Lyon", "0611111111", "CD456")
        ));

        Personne.supprimer(id);
    }

    // ==========================================
    // TESTS PILOTE
    // ==========================================

    @Test
    void piloteCrudEtMiseAJourPartielle() {
        String id = idUnique("PILOTE");

        Pilote pilote = new Pilote(
                id,
                "Paul",
                "Nice",
                "0600000000",
                "EMP-" + id,
                LocalDate.of(2020, 1, 15),
                "ATPL",
                1200.0
        );

        assertTrue(Pilote.ajouter(pilote));
        assertSame(pilote, Pilote.chercher(id));

        // Le cast évite l'ambiguïté avec la méthode héritée de Employe.
        assertTrue(Pilote.modifier(id, "CPL", (Double) null));

        assertEquals("CPL", pilote.getLicense());
        assertEquals(1200.0, pilote.getHeuresDeVol());

        assertTrue(Pilote.modifier(id, null, 1350.5));
        assertEquals(1350.5, pilote.getHeuresDeVol());

        assertTrue(Pilote.supprimer(id));
        assertNull(Pilote.chercher(id));
    }

    // ==========================================
    // TESTS PASSAGER
    // ==========================================

    @Test
    void passagerPeutReserverUnVolEtConsulterSesReservations() {
        Passager passager = nouveauPassager();
        Vol vol = new Vol();

        Reservation reservation = passager.reserverVol(vol);

        assertNotNull(reservation);
        assertSame(passager, reservation.getPassager());
        assertSame(vol, reservation.getVol());

        assertEquals(
                StatutReservation.EN_ATTENTE,
                reservation.getStatut()
        );

        assertEquals(1, passager.obtenirReservation().size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> passager.obtenirReservation().clear()
        );
    }

    @Test
    void passagerNePeutPasReserverDeuxFoisLeMemeVolTantQueReservationActive() {
        Passager passager = nouveauPassager();
        Vol vol = new Vol();

        passager.reserverVol(vol);

        assertThrows(
                IllegalStateException.class,
                () -> passager.reserverVol(vol)
        );
    }

    @Test
    void passagerPeutReserverDeNouveauApresAnnulation() {
        Passager passager = nouveauPassager();
        Vol vol = new Vol();

        Reservation premiere = passager.reserverVol(vol);
        passager.annluerReservation(premiere);

        assertEquals(
                StatutReservation.ANNULEE,
                premiere.getStatut()
        );

        Reservation seconde = passager.reserverVol(vol);

        assertNotSame(premiere, seconde);

        assertEquals(
                StatutReservation.EN_ATTENTE,
                seconde.getStatut()
        );
    }

    // ==========================================
    // TESTS RESERVATION
    // ==========================================

    @Test
    void reservationPeutEtreConfirmeePuisAnnulee() {
        Passager passager = nouveauPassager();

        Reservation reservation = passager.reserverVol(new Vol());

        reservation.confirmerReservation();

        assertEquals(
                StatutReservation.CONFIRMEE,
                reservation.getStatut()
        );

        assertThrows(
                IllegalStateException.class,
                reservation::confirmerReservation
        );

        reservation.annulerReservation();

        assertEquals(
                StatutReservation.ANNULEE,
                reservation.getStatut()
        );

        assertThrows(
                IllegalStateException.class,
                reservation::annulerReservation
        );
    }

    @Test
    void reservationModifieeRevientEnAttente() {
        Passager passager = nouveauPassager();

        Vol ancienVol = new Vol();
        Vol nouveauVol = new Vol();

        Reservation reservation = passager.reserverVol(ancienVol);

        reservation.confirmerReservation();
        reservation.modifierReservation(nouveauVol);

        assertSame(nouveauVol, reservation.getVol());

        assertEquals(
                StatutReservation.EN_ATTENTE,
                reservation.getStatut()
        );
    }

    @Test
    void reservationRefuseVolNulEtModificationApresAnnulation() {
        Passager passager = nouveauPassager();

        assertThrows(
                IllegalArgumentException.class,
                () -> passager.reserverVol(null)
        );

        Reservation reservation = passager.reserverVol(new Vol());

        reservation.annulerReservation();

        assertThrows(
                IllegalArgumentException.class,
                () -> reservation.modifierReservation(null)
        );

        assertThrows(
                IllegalStateException.class,
                () -> reservation.modifierReservation(new Vol())
        );
    }

    @Test
    void passagerNePeutPasAnnulerReservationDUnAutrePassager() {
        Passager proprietaire = nouveauPassager();
        Passager autre = nouveauPassager();

        Reservation reservation = proprietaire.reserverVol(new Vol());

        assertThrows(
                IllegalArgumentException.class,
                () -> autre.annluerReservation(reservation)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> proprietaire.annluerReservation(null)
        );
    }

    @Test
    void crudReservationEnregistreEtSupprimeUneReservation() {
        Passager passager = nouveauPassager();

        Reservation reservation = passager.reserverVol(new Vol());
        String numero = reservation.getNumeroReservation();

        assertTrue(Reservation.ajouter(reservation));
        assertSame(reservation, Reservation.chercher(numero));

        assertFalse(Reservation.ajouter(reservation));

        assertTrue(Reservation.supprimer(numero));
        assertNull(Reservation.chercher(numero));

        assertFalse(Reservation.supprimer(numero));
    }

    // ==========================================
    // TESTS AEROPORT
    // ==========================================

    @Test
    void aeroportCrudEtModificationPartielle() {
        String nom = idUnique("AEROPORT");

        Aéroport aeroport = new Aéroport();

        aeroport.affecterVol(
                "Aéroport international",
                "Paris",
                nom
        );

        assertTrue(Aéroport.ajouter(aeroport));
        assertSame(aeroport, Aéroport.chercher(nom));

        assertTrue(Aéroport.modifier(nom, "Lyon", null));

        assertEquals("Lyon", aeroport.getVille());
        assertEquals(
                "Aéroport international",
                aeroport.getDescription()
        );

        assertTrue(Aéroport.supprimer(nom));
        assertNull(Aéroport.chercher(nom));
    }

    // ==========================================
    // TESTS VOL
    // ==========================================

    @Test
    void volAnnulationEtModificationDesHoraires() {
        Vol vol = new Vol();

        var depart = java.time.LocalDateTime.of(
                2026, 5, 10, 10, 0
        );

        var arrivee = java.time.LocalDateTime.of(
                2026, 5, 10, 12, 0
        );

        vol.modifierVol(depart, arrivee);

        assertEquals(depart, vol.getDateHeureDepart());
        assertEquals(arrivee, vol.getDateHeureArrivee());

        vol.annulerVol();

        assertEquals("Annulé", vol.getEtat());
    }

    // ==========================================
    // TESTS MOCKITO : SIMULATION DE L'API
    // ==========================================

    @Test
    void testChargerVolsSucces() throws Exception {

        when(reponseMock.statusCode()).thenReturn(200);
        when(reponseMock.body()).thenReturn("{\"vols\":[]}");

        doReturn(reponseMock).when(clientMock).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );

        assertTrue(clientApi.chargerVols().isEmpty());

        verify(clientMock, times(1)).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );
    }

    @Test
    void testErreur404() throws Exception {

        when(reponseMock.statusCode()).thenReturn(404);

        doReturn(reponseMock).when(clientMock).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );

        ErreurApi erreur = assertThrows(
                ErreurApi.class,
                () -> clientApi.chargerVols()
        );

        assertTrue(erreur.getMessage().contains("404"));
    }

    @Test
    void testErreur500() throws Exception {

        when(reponseMock.statusCode()).thenReturn(500);

        doReturn(reponseMock).when(clientMock).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );

        ErreurApi erreur = assertThrows(
                ErreurApi.class,
                () -> clientApi.chargerVols()
        );

        assertTrue(erreur.getMessage().contains("500"));
    }

    @Test
    void testJsonInvalide() throws Exception {

        when(reponseMock.statusCode()).thenReturn(200);
        when(reponseMock.body()).thenReturn("{json invalide");

        doReturn(reponseMock).when(clientMock).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );

        ErreurApi erreur = assertThrows(
                ErreurApi.class,
                () -> clientApi.chargerVols()
        );

        assertTrue(
                erreur.getMessage().contains("JSON invalide")
        );
    }

    @Test
    void testServeurInaccessible() throws Exception {

        doThrow(new IOException("Connexion impossible"))
                .when(clientMock).send(
                        any(HttpRequest.class),
                        any(HttpResponse.BodyHandler.class)
                );

        ErreurApi erreur = assertThrows(
                ErreurApi.class,
                () -> clientApi.chargerVols()
        );

        assertTrue(
                erreur.getMessage().contains("Serveur injoignable")
        );
    }
}
