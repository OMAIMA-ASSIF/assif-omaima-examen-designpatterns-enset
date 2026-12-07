package net.omaima.domain.tarification;

import java.util.Objects;

/** Adapter*/
public final class AdaptateurAncienCalculateur implements PolitiqueTarifaire {
    private final AncienCalculateur ancienCalculateur;

    public AdaptateurAncienCalculateur(AncienCalculateur ancienCalculateur) {
        this.ancienCalculateur = Objects.requireNonNull(ancienCalculateur);
    }

    @Override
    public double calculerPrix(double poidsKg, double distanceKm) {
        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif.");
        }
        long grammesArrondis = Math.round(poidsKg * 1000.0);
        if (grammesArrondis > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Le poids est trop élevé pour l'ancien calculateur.");
        }
        int centimes = ancienCalculateur.prixCentimes((int) grammesArrondis, distanceKm);
        return centimes / 100.0;
    }

    @Override
    public String nom() {
        return "Ancien calculateur adapté";
    }
}
