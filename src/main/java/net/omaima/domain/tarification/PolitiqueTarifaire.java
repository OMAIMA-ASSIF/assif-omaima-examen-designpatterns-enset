package net.omaima.domain.tarification;

/*Contrat Strategy*/
public interface PolitiqueTarifaire {
    double calculerPrix(double poidsKg, double distanceKm);

    String nom();
}
