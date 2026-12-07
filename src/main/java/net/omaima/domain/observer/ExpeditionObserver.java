package net.omaima.domain.observer;


import net.omaima.domain.model.Expedition;

@FunctionalInterface
public interface ExpeditionObserver {
    void notifier(Expedition expedition, ChangementEtat changement);
}
