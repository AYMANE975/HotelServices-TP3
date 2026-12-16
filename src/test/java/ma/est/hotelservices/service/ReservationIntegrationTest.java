package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

import org.junit.jupiter.api.Test;

class ReservationIntegrationTest {

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        assertNull(reservationService.reserver(ch101, demandeC02, "C02"));
        assertTrue(reservationService.annuler(r1.getId(), "C01", false));

        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertNotNull(r2);
        assertTrue(reservationService.getReservations().stream()
                .anyMatch(r -> r.getId().equals(r2.getId())
                        && r.getStatut() == StatutReservation.CONFIRMEE));
        assertEquals(3, notif.getNotifications().size());
    }

    @Test
    void consultationClient_filtreUniquementSesReservations() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);

        Reservation a = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 5), 2), "C01");
        Reservation b = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2), "C01");
        Reservation c = reservationService.reserver(ch102,
                new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 5), 2), "C02");

        List<Reservation> toutes = reservationService.getReservations();

        List<Reservation> resC01 = toutes.stream()
                .map(r -> reservationService.consulter(r.getId(), "C01", false))
                .filter(r -> r != null)
                .toList();
        List<Reservation> resC02 = toutes.stream()
                .map(r -> reservationService.consulter(r.getId(), "C02", false))
                .filter(r -> r != null)
                .toList();

        assertEquals(List.of(a, b), resC01);
        assertEquals(List.of(c), resC02);
        assertEquals(3, toutes.size());
    }
}