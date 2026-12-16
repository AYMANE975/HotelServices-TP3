package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    /**
     * Retourne les chambres disponibles pour la demande.
     *
     * @param chambres catalogue des chambres candidates
     * @param demande demande du client (dates et nombre de personnes)
     * @param reservations réservations existantes à prendre en compte
     * @param disponibiliteService service qui vérifie la disponibilité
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
        // Seules les chambres disponibles sont retenues.
        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande,
                    reservations)) {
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
            // Capacité illisible : valeur par défaut documentée.
            return 0;
        }
    }
}