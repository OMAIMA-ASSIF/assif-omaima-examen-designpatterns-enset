package net.omaima.domain.model;

import net.omaima.domain.enums.StatutExpedition;

public final class EtatLivree implements EtatExpedition {
    @Override
    public StatutExpedition statut() {
        return StatutExpedition.LIVREE;
    }
}
