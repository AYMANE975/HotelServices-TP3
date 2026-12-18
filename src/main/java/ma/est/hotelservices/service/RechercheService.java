package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    /**
     * Recherche les chambres disponibles pour la demande.
     *
     * @param chambres chambres candidates
     * @param demande demande du client (dates et nombre de personnes)
     * @param reservations réservations existantes, ou null si aucune
     * @param disponibiliteService service de vérification de disponibilité
     * @return les chambres disponibles, ou une liste vide si les
     *         paramètres sont invalides
     */
    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
            List<Reservation> reservations,
            DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (!parametresValides(chambres, demande, disponibiliteService)) {
            return resultat;
        }
        Map<String, List<Reservation>> parChambre =
                indexerReservations(reservations);
        for (Chambre chambre : chambres) {
            List<Reservation> reservationsChambre =
                    parChambre.getOrDefault(chambre.getNumero(), List.of());
            if (disponibiliteService.disponible(chambre, demande,
                    reservationsChambre)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

    private boolean parametresValides(List<Chambre> chambres,
            Demande demande, DisponibiliteService disponibiliteService) {
        if (chambres == null) {
            return false;
        }
        if (disponibiliteService == null) {
            return false;
        }
        if (demande == null) {
            return false;
        }
        return demande.datesValides();
    }

    // Indexation unique: chaque chambre ne voit que ses réservations.
    private Map<String, List<Reservation>> indexerReservations(
            List<Reservation> reservations) {
        Map<String, List<Reservation>> parChambre = new HashMap<>();
        for (Reservation reservation
                : Optional.ofNullable(reservations).orElse(List.of())) {
            parChambre.computeIfAbsent(reservation.getNumeroChambre(),
                    numero -> new ArrayList<>()).add(reservation);
        }
        return parChambre;
    }

    /**
     * Convertit un texte en capacité.
     *
     * @param texte texte à convertir
     * @return la capacité lue, ou 0 si le texte est illisible
     */
    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            // Capacité illisible: valeur par défaut documentée.
            return 0;
        }
    }
}