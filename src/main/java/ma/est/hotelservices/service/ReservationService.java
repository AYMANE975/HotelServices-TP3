package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

/** Gère les réservations dans une liste locale et isolée. */
public class ReservationService {
    private final List<Reservation> reservations = new ArrayList<>();
    private final DisponibiliteService disponibiliteService;
    private final NotificationService notificationService;
    private int prochainNumero = 1;

    /**
     * Crée le service avec ses dépendances.
     *
     * @param disponibiliteService service de vérification de disponibilité
     * @param notificationService service de notification simulée
     */
    public ReservationService(DisponibiliteService disponibiliteService,
            NotificationService notificationService) {
        this.disponibiliteService = disponibiliteService;
        this.notificationService = notificationService;
    }

    /**
     * Réserve la chambre si elle est disponible pour la demande.
     *
     * @param chambre chambre demandée
     * @param demande demande du client (dates et nombre de personnes)
     * @param idClient identifiant du client, obligatoire
     * @return la réservation confirmée, ou null si la chambre
     *         n'est pas disponible
     */
    public Reservation reserver(Chambre chambre, Demande demande,
            String idClient) {
        if (idClient == null || idClient.isBlank()) {
            throw new IllegalArgumentException(
                    "Le client générique est obligatoire.");
        }
        if (!disponibiliteService.disponible(chambre, demande,
                reservations)) {
            return null;
        }
        String id = String.format("R%02d", prochainNumero);
        prochainNumero++;
        Reservation reservation = new Reservation(id, idClient,
                chambre.getNumero(), demande.getArrivee(),
                demande.getDepart());
        reservations.add(reservation);
        notificationService.simuler(idClient,
                "Réservation confirmée : " + id);
        return reservation;
    }

    /**
     * Consulte une réservation si l'acteur y a accès.
     *
     * @param idReservation identifiant de la réservation
     * @param idActeur identifiant de la personne qui consulte
     * @param reception true si l'acteur est la réception
     * @return la réservation, ou null si elle est introuvable
     *         ou si l'accès est refusé
     */
    public Reservation consulter(String idReservation, String idActeur,
            boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return null;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return null;
        }
        return reservation;
    }

    /**
     * Annule une réservation si l'acteur y a accès.
     *
     * @param idReservation identifiant de la réservation
     * @param idActeur identifiant de la personne qui annule
     * @param reception true si l'acteur est la réception
     * @return true si l'annulation a eu lieu, false sinon
     */
    public boolean annuler(String idReservation, String idActeur,
            boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return false;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return false;
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return false;
        }
        reservation.annuler();
        notificationService.simuler(idActeur,
                "Réservation annulée : " + idReservation);
        return true;
    }

    /**
     * Retourne les réservations enregistrées.
     *
     * @return la liste des réservations, non modifiable
     */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    private Reservation trouver(String idReservation) {
        if (reservations.size() == 0) {
            return null;
        }
        for (Reservation reservation : reservations) {
            if (Objects.equals(reservation.getId(), idReservation)) {
                return reservation;
            }
        }
        return null;
    }
}