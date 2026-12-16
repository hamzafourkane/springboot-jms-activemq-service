package com.messaging.orders.consumer;

import com.messaging.orders.model.Commande;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class CommandeConsumer {

    private static final Logger log = LoggerFactory.getLogger(CommandeConsumer.class);

    /**
     * Consomme les commandes depuis la queue Point-to-Point.
     * Un montant négatif lève une exception métier afin de déclencher la politique
     * de relivraison du broker puis le routage vers la Dead Letter Queue.
     */
    @JmsListener(destination = "${app.queue.commandes}")
    public void recevoirCommande(Commande commande) {
        log.info("Commande reçue depuis la queue : {}", commande);

        if (commande.getMontant().signum() < 0) {
            throw new IllegalArgumentException("Montant négatif invalide pour la commande : " + commande.getId());
        }

        log.info("Commande {} traitée avec succès pour le client {}", commande.getId(), commande.getClient());
    }

    /**
     * Abonné Email rattaché au topic de notifications.
     */
    @JmsListener(destination = "${app.topic.notifications}", containerFactory = "topicListenerFactory")
    public void abonneEmail(String message) {
        log.info("[EmailSubscriber] Notification reçue : {}", message);
    }

    /**
     * Abonné SMS rattaché au topic de notifications.
     */
    @JmsListener(destination = "${app.topic.notifications}", containerFactory = "topicListenerFactory")
    public void abonneSms(String message) {
        log.info("[SmsSubscriber] Notification reçue : {}", message);
    }
}
