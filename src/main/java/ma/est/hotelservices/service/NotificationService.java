package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.est.hotelservices.modele.Notification;

/** Conserve les notifications en mémoire, sans aucun envoi réel. */
public class NotificationService {
    private final List<Notification> notifications = new ArrayList<>();

    /**
     * Simule l'envoi d'une notification en la conservant en mémoire.
     *
     * @param destinataire identifiant du destinataire
     * @param message texte de la notification
     */
    public void simuler(String destinataire, String message) {
        notifications.add(new Notification(destinataire, message));
        System.out.println("Notification pour " + destinataire + " : " + message);
    }

    /**
     * Retourne les notifications simulées.
     *
     * @return la liste des notifications, non modifiable
     */
    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}