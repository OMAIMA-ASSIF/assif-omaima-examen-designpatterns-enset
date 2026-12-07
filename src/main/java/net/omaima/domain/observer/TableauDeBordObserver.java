package net.omaima.domain.observer;

import net.omaima.domain.model.Expedition;

import java.util.logging.Logger;

public final class TableauDeBordObserver implements ExpeditionObserver {
    private static final Logger LOGGER = Logger.getLogger(TableauDeBordObserver.class.getName());

    @Override
    public void notifier(Expedition expedition, ChangementEtat changement) {
        LOGGER.info(() -> "[TABLEAU DE BORD] " + expedition.colis().reference() + " : "
                + changement.ancienEtat() + " -> " + changement.nouvelEtat());
    }
}
