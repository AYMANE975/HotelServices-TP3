package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    void arriveeNulleDoitRendreLesDatesInvalides() {
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);

        assertFalse(demande.datesValides());
    }

    @Test
    void departNulDoitRendreLesDatesInvalides() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    void arriveeEgaleAuDepartDoitRendreLesDatesInvalides() {
        Demande demande = demande(10, 10);

        assertFalse(demande.datesValides());
    }

    @Test
    void arriveeApresLeDepartDoitRendreLesDatesInvalides() {
        Demande demande = demande(12, 10);

        assertFalse(demande.datesValides());
    }

    @Test
    void arriveeAvantLeDepartDoitRendreLesDatesValides() {
        Demande demande = demande(8, 12);

        assertTrue(demande.datesValides());
    }

    private Demande demande(int jourArrivee, int jourDepart) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), 2);
    }
}