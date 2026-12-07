package net.omaima.domain.model;

import net.omaima.domain.enums.StatutExpedition;

public final class EtatEnTransit implements EtatExpedition {
    @Override
    public StatutExpedition statut() {
        return StatutExpedition.EN_TRANSIT;
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        expedition.changerEtat(new EtatLivree());
    }
}
