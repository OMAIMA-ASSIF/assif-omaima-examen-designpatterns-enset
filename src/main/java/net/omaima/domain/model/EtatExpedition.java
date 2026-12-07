package net.omaima.domain.model;

import net.omaima.domain.enums.StatutExpedition;

/** État du pattern State : chaque état autorise uniquement ses opérations. */
public interface EtatExpedition {
    StatutExpedition statut();

    default void ajouterTroncon(Expedition expedition, TronconTarifable troncon) {
        throw new IllegalStateException("Modification interdite lorsque l'expédition est " + statut() + ".");
    }

    default void expedier(Expedition expedition) {
        throw new IllegalStateException("Expédition impossible lorsque l'état est " + statut() + ".");
    }

    default void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("Confirmation impossible lorsque l'état est " + statut() + ".");
    }
}
