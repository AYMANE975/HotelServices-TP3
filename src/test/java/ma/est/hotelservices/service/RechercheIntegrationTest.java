package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.Test;

class RechercheIntegrationTest {

    private final DisponibiliteService dispo = new DisponibiliteService();
    private final NotificationService notif = new NotificationService();
    private final RechercheService recherche = new RechercheService();
    private final ReservationService reservationService = new ReservationService(dispo, notif);

    private final Chambre ch101 = new Chambre("CH101", 2);
    private final Chambre ch102 = new Chambre("CH102", 4);
    private final Chambre ch103 = new Chambre("CH103", 2);
    private final List<Chambre> catalogue = List.of(ch101, ch102, ch103);

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        Reservation r = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2), "C01");
        assertNotNull(r);

        List<Chambre> pour2 = recherche.rechercher(catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2),
                reservationService.getReservations(), dispo);
        List<Chambre> pour3 = recherche.rechercher(catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 3),
                reservationService.getReservations(), dispo);

        assertEquals(List.of(ch102, ch103), pour2);
        assertEquals(List.of(ch102), pour3);
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {
        Reservation r = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2), "C01");
        assertTrue(reservationService.annuler(r.getId(), "C01", false));

        List<Chambre> resultat = recherche.rechercher(catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2),
                reservationService.getReservations(), dispo);

        assertEquals(List.of(ch101, ch102, ch103), resultat);
    }
}