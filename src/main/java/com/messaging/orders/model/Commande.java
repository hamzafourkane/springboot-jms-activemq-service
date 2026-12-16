package com.messaging.orders.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Commande implements Serializable {
    private String id;
    private String client;
    private BigDecimal montant;

    /** Constructeur par défaut requis pour la désérialisation JSON. */
    public Commande() {}

    public Commande(String id, String client, BigDecimal montant) {
        this.id = id;
        this.client = client;
        this.montant = montant;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getClient() { return client; }
    public void setClient(String client) { this.client = client; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    @Override
    public String toString() {
        return "Commande [id=" + id + ", client=" + client + ", montant=" + montant + "]";
    }
}
