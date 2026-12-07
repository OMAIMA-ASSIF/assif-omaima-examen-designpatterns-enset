package net.omaima.domain.model;

import net.omaima.domain.option.OptionTarifaire;
import net.omaima.domain.tarification.PolitiqueTarifaire;

import java.util.Objects;

/** Decorator : enveloppe un tronçon et ajoute le supplément d'une option. */
public final class TronconAvecOption implements TronconTarifable {
    private final TronconTarifable composant;
    private final OptionTarifaire option;

    public TronconAvecOption(TronconTarifable composant, OptionTarifaire option) {
        this.composant = Objects.requireNonNull(composant);
        this.option = Objects.requireNonNull(option);
        if (!Double.isFinite(option.supplementDH()) || option.supplementDH() < 0) {
            throw new IllegalArgumentException("Le supplément de l'option doit être positif ou nul.");
        }
    }

    @Override
    public Site depart() {
        return composant.depart();
    }

    @Override
    public Site arrivee() {
        return composant.arrivee();
    }

    @Override
    public double distanceKm() {
        return composant.distanceKm();
    }

    @Override
    public double calculerCout(Colis colis) {
        return composant.calculerCout(colis) + option.supplementDH();
    }

    @Override
    public void remplacerPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        composant.remplacerPolitiqueTarifaire(politiqueTarifaire);
    }

    @Override
    public String descriptionTarifaire() {
        return composant.descriptionTarifaire() + " + " + option.description();
    }
}
