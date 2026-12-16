package com.messaging.orders.controller;

import com.messaging.orders.model.Commande;
import com.messaging.orders.producer.CommandeProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CommandeController {

    private final CommandeProducer producer;

    public CommandeController(CommandeProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/commandes")
    public ResponseEntity<String> creerCommande(@RequestBody Commande commande) {
        producer.envoyerCommande(commande);
        return ResponseEntity.accepted().body("Commande acceptée pour traitement asynchrone : " + commande.getId());
    }

    @PostMapping("/notifications")
    public ResponseEntity<String> notifier(@RequestParam String message) {
        producer.envoyerNotification(message);
        return ResponseEntity.accepted().body("Notification diffusée sur le topic");
    }
}
