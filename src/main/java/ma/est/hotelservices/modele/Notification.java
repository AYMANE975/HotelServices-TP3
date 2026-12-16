package ma.est.hotelservices.modele;

/** Une notification simulée, sans envoi vers un service externe. */
public class Notification {
    private final String destinataire;
    private final String message;

    /**
     * Crée une notification simulée.
     *
     * @param destinataire identifiant du destinataire
     * @param message texte de la notification
     */
    public Notification(String destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
    }

    /**
     * Retourne le destinataire de la notification.
     *
     * @return l'identifiant du destinataire
     */
    public String getDestinataire() {
        return destinataire;
    }

    /**
     * Retourne le texte de la notification.
     *
     * @return le texte de la notification
     */
    public String getMessage() {
        return message;
    }
}