package net.omaima.domain.model;


public interface TronconTarifable {
    Site depart();

    Site arrivee();

    double distanceKm();

    double calculerCout(Colis colis);

    void remplacerPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire);

    String descriptionTarifaire();
}
