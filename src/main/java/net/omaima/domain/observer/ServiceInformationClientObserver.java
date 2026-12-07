package net.omaima.domain.observer;

import net.omaima.domain.model.Expedition;

import java.util.logging.Logger;

public final class ServiceInformationClientObserver implements ExpeditionObserver {
    private static final Logger LOGGER = Logger.getLogger(ServiceInformationClientObserver.class.getName());

    @Override
    public void notifier(Expedition expedition, ChangementEtat changement) {
        LOGGER.info(() -> "[INFORMATION CLIENT] Colis " + expedition.colis().reference()
                + " : nouveau statut " + changement.nouvelEtat());
    }
}
