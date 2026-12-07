package net.omaima.domain.model;

import net.omaima.domain.tarification.PolitiqueTarifaire;

import java.util.Objects;

public final class Troncon implements TronconTarifable {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politiqueTarifaire;

    public Troncon(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politiqueTarifaire) {
        this.depart = Objects.requireNonNull(depart, "Le site de départ est obligatoire.");
        this.arrivee = Objects.requireNonNull(arrivee, "Le site d'arrivée est obligatoire.");
        if (depart.code().equals(arrivee.code())) {
            throw new IllegalArgumentException("Un tronçon doit relier deux sites différents.");
        }
        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive.");
        }
        this.distanceKm = distanceKm;
        this.politiqueTarifaire = Objects.requireNonNull(politiqueTarifaire, "La politique tarifaire est obligatoire.");
    }

    @Override
    public Site depart() {
        return depart;
    }

    @Override
    public Site arrivee() {
        return arrivee;
    }

    @Override
    public double distanceKm() {
        return distanceKm;
    }

    @Override
    public double calculerCout(Colis colis) {
        Objects.requireNonNull(colis, "Le colis est obligatoire.");
        return politiqueTarifaire.calculerPrix(colis.poidsKg(), distanceKm);
    }

    @Override
    public void remplacerPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        this.politiqueTarifaire = Objects.requireNonNull(politiqueTarifaire);
    }

    @Override
    public String descriptionTarifaire() {
        return politiqueTarifaire.nom();
    }
}
