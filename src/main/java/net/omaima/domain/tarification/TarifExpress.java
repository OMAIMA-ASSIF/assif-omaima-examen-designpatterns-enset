package net.omaima.domain.tarification;

public final class TarifExpress implements PolitiqueTarifaire {
    @Override
    public double calculerPrix(double poidsKg, double distanceKm) {
        return 10.0 + 0.12 * distanceKm + 2.0 * poidsKg;
    }

    @Override
    public String nom() {
        return "Express";
    }
}
