package net.omaima.domain.tarification;

public final class TarifStandard implements PolitiqueTarifaire {
    @Override
    public double calculerPrix(double poidsKg, double distanceKm) {
        return 5.0 + 0.08 * distanceKm + 1.50 * poidsKg;
    }

    @Override
    public String nom() {
        return "Standard";
    }
}
