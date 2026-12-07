package net.omaima.domain.model;

import net.omaima.domain.enums.StatutExpedition;
import net.omaima.domain.observer.ChangementEtat;
import net.omaima.domain.observer.ExpeditionObserver;
import net.omaima.domain.option.OptionTarifaire;
import net.omaima.domain.tarification.PolitiqueTarifaire;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Expedition {
    private static final Logger LOGGER = Logger.getLogger(Expedition.class.getName());

    private final Colis colis;
    private final List<TronconTarifable> itineraire = new ArrayList<>();
    private final CopyOnWriteArrayList<ExpeditionObserver> observateurs = new CopyOnWriteArrayList<>();
    private EtatExpedition etat = new EtatPreparation();

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis, "Le colis est obligatoire.");
    }

    public Colis colis() {
        return colis;
    }

    public StatutExpedition statut() {
        return etat.statut();
    }

    public List<TronconTarifable> itineraire() {
        return List.copyOf(itineraire);
    }

    public void ajouterTroncon(TronconTarifable troncon) {
        etat.ajouterTroncon(this, troncon);
    }

    public void ajouterOption(int indexTroncon, OptionTarifaire option) {
        verifierPreparation();
        Objects.requireNonNull(option, "L'option est obligatoire.");
        TronconTarifable troncon = obtenirTroncon(indexTroncon);
        itineraire.set(indexTroncon, new TronconAvecOption(troncon, option));
    }

    public void remplacerPolitiqueTarifaire(int indexTroncon, PolitiqueTarifaire politiqueTarifaire) {
        verifierPreparation();
        obtenirTroncon(indexTroncon).remplacerPolitiqueTarifaire(Objects.requireNonNull(politiqueTarifaire));
    }

    public double estimerCout() {
        if (!estItineraireValide()) {
            throw new IllegalStateException("L'estimation exige un itinéraire valide.");
        }
        return itineraire.stream().mapToDouble(troncon -> troncon.calculerCout(colis)).sum();
    }

    public boolean estItineraireValide() {
        if (itineraire.isEmpty()) {
            return false;
        }
        for (int i = 1; i < itineraire.size(); i++) {
            String codeArriveePrecedente = itineraire.get(i - 1).arrivee().code();
            String codeDepartSuivant = itineraire.get(i).depart().code();
            if (!codeArriveePrecedente.equals(codeDepartSuivant)) {
                return false;
            }
        }
        return true;
    }

    public void expedier() {
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    public void abonner(ExpeditionObserver observateur) {
        observateurs.addIfAbsent(Objects.requireNonNull(observateur));
    }

    public void desabonner(ExpeditionObserver observateur) {
        observateurs.remove(observateur);
    }

    void ajouterTronconInterne(TronconTarifable troncon) {
        if (!itineraire.isEmpty()) {
            String codeArrivee = itineraire.get(itineraire.size() - 1).arrivee().code();
            if (!codeArrivee.equals(troncon.depart().code())) {
                throw new IllegalArgumentException("Itinéraire discontinu : le tronçon doit commencer au site " + codeArrivee + ".");
            }
        }
        itineraire.add(troncon);
    }

    void changerEtat(EtatExpedition nouvelEtat) {
        StatutExpedition ancienStatut = etat.statut();
        this.etat = Objects.requireNonNull(nouvelEtat);
        ChangementEtat changement = new ChangementEtat(ancienStatut, nouvelEtat.statut(), Instant.now());
        for (ExpeditionObserver observateur : observateurs) {
            try {
                observateur.notifier(this, changement);
            } catch (RuntimeException exception) {
                LOGGER.log(Level.WARNING, "Un observateur n'a pas pu traiter le changement d'état.", exception);
            }
        }
    }

    private TronconTarifable obtenirTroncon(int index) {
        if (index < 0 || index >= itineraire.size()) {
            throw new IndexOutOfBoundsException("Aucun tronçon à l'index " + index);
        }
        return itineraire.get(index);
    }

    private void verifierPreparation() {
        if (etat.statut() != StatutExpedition.PREPARATION) {
            throw new IllegalStateException("Cette opération est autorisée uniquement en Préparation.");
        }
    }
}
