package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /**
 * Indique si la chambre peut accepter la demande.
 *
 * @param chambre chambre candidate
 * @param demande demande du client (dates et nombre de personnes)
 * @param reservations réservations existantes, ou null si aucune
 * @return true si la chambre est libre et adaptée, false sinon
 */
    public boolean disponible(Chambre chambre, Demande demande,
            List<Reservation> reservations) {
        if (!parametresValides(chambre, demande)) {
            return false;
        }
        if (!capaciteAcceptee(chambre, demande)) {
            return false;
        }
        return aucunConflit(chambre, demande, reservations);
    }

    private boolean parametresValides(Chambre chambre, Demande demande) {
        if (chambre == null) {
            return false;
        }
        if (demande == null) {
            return false;
        }
        return demande.datesValides();
    }

    private boolean capaciteAcceptee(Chambre chambre, Demande demande) {
        return demande.getNombrePersonnes() > 0
                && demande.getNombrePersonnes() <= chambre.getCapacite();
    }

    private boolean aucunConflit(Chambre chambre, Demande demande,
            List<Reservation> reservations) {
        if (reservations == null) {
            return true;
        }
        for (Reservation reservation : reservations) {
            if (reservation.estEnConflit(chambre, demande)) {
                return false;
            }
        }
        return true;
    }
}