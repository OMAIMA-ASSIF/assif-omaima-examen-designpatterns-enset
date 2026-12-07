package net.omaima.domain.tarification;

@FunctionalInterface
public interface AncienCalculateur {
    int prixCentimes(int poidsGrammes, double distanceKm);
}
