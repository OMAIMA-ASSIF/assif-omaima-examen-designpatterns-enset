package net.omaima.domain.model;

import net.omaima.domain.enums.StatutExpedition;

import java.util.Objects;

public final class EtatPreparation implements EtatExpedition {
    @Override
    public StatutExpedition statut() {
        return StatutExpedition.PREPARATION;
    }

    @Override
    public void ajouterTroncon(Expedition expedition, TronconTarifable troncon) {
        expedition.ajouterTronconInterne(Objects.requireNonNull(troncon, "Le tronçon est obligatoire."));
    }

    @Override
    public void expedier(Expedition expedition) {
        if (!expedition.estItineraireValide()) {
            throw new IllegalStateException("Impossible d'expédier : l'itinéraire est vide ou invalide.");
        }
        expedition.changerEtat(new EtatEnTransit());
    }
}
