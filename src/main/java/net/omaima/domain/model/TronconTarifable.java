package net.omaima.domain.model;


import net.omaima.domain.tarification.PolitiqueTarifaire;

public interface TronconTarifable {
    Site depart();

    Site arrivee();

    double distanceKm();

    double calculerCout(Colis colis);

    void remplacerPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire);

    String descriptionTarifaire();
}
