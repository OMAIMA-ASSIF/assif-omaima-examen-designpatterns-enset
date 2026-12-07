package net.omaima.application;

import net.omaima.domain.enums.StatutExpedition;
import net.omaima.domain.model.Colis;
import net.omaima.domain.model.Expedition;
import net.omaima.domain.model.TronconTarifable;
import net.omaima.domain.observer.ExpeditionObserver;
import net.omaima.domain.option.OptionTarifaire;
import net.omaima.domain.tarification.PolitiqueTarifaire;
import net.omaima.security.RequiresRole;
import net.omaima.security.Role;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class ExpeditionService {
    private final ConcurrentMap<String, Expedition> expeditions = new ConcurrentHashMap<>();

    public String creerExpedition(Colis colis) {
        Objects.requireNonNull(colis, "Le colis est obligatoire.");
        Expedition expedition = new Expedition(colis);
        Expedition precedente = expeditions.putIfAbsent(colis.reference(), expedition);
        if (precedente != null) {
            throw new IllegalArgumentException("Une expédition existe déjà pour la référence " + colis.reference());
        }
        return colis.reference();
    }

    public void ajouterTroncon(String referenceColis, TronconTarifable troncon) {
        trouver(referenceColis).ajouterTroncon(troncon);
    }

    public void ajouterOption(String referenceColis, int indexTroncon, OptionTarifaire option) {
        trouver(referenceColis).ajouterOption(indexTroncon, option);
    }

    public void remplacerPolitiqueTarifaire(String referenceColis, int indexTroncon,
                                             PolitiqueTarifaire nouvellePolitique) {
        trouver(referenceColis).remplacerPolitiqueTarifaire(indexTroncon, nouvellePolitique);
    }

    public double estimerCout(String referenceColis) {
        return trouver(referenceColis).estimerCout();
    }

    @RequiresRole(Role.AGENT)
    public void expedier(String referenceColis) {
        trouver(referenceColis).expedier();
    }

    @RequiresRole(Role.AGENT)
    public void confirmerLivraison(String referenceColis) {
        trouver(referenceColis).confirmerLivraison();
    }

    public void abonner(String referenceColis, ExpeditionObserver observer) {
        trouver(referenceColis).abonner(observer);
    }

    public void desabonner(String referenceColis, ExpeditionObserver observer) {
        trouver(referenceColis).desabonner(observer);
    }

    public StatutExpedition obtenirStatut(String referenceColis) {
        return trouver(referenceColis).statut();
    }

    public int nombreTroncons(String referenceColis) {
        return trouver(referenceColis).itineraire().size();
    }

    private Expedition trouver(String referenceColis) {
        if (referenceColis == null || referenceColis.isBlank()) {
            throw new IllegalArgumentException("La référence du colis est obligatoire.");
        }
        Expedition expedition = expeditions.get(referenceColis);
        if (expedition == null) {
            throw new IllegalArgumentException("Aucune expédition trouvée pour " + referenceColis);
        }
        return expedition;
    }
}
