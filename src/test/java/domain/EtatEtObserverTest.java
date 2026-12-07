package domain;

import net.omaima.domain.enums.StatutExpedition;
import net.omaima.domain.enums.TypeSite;
import net.omaima.domain.model.Colis;
import net.omaima.domain.model.Expedition;
import net.omaima.domain.model.Site;
import net.omaima.domain.model.Troncon;
import net.omaima.domain.observer.ChangementEtat;
import net.omaima.domain.tarification.TarifStandard;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EtatEtObserverTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);

    @Test
    void respecteLaSequencePreparationTransitLivree() {
        Expedition expedition = new Expedition(new Colis("ET-1", 1.5));
        assertEquals(StatutExpedition.PREPARATION, expedition.statut());

        assertThrows(IllegalStateException.class, expedition::expedier);
        assertEquals(StatutExpedition.PREPARATION, expedition.statut());

        expedition.ajouterTroncon(new Troncon(casa, rabat, 90, new TarifStandard()));
        expedition.expedier();
        assertEquals(StatutExpedition.EN_TRANSIT, expedition.statut());

        assertThrows(IllegalStateException.class,
                () -> expedition.ajouterTroncon(new Troncon(rabat,
                        new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS), 20, new TarifStandard())));
        assertEquals(StatutExpedition.EN_TRANSIT, expedition.statut());

        expedition.confirmerLivraison();
        assertEquals(StatutExpedition.LIVREE, expedition.statut());
        assertThrows(IllegalStateException.class, expedition::confirmerLivraison);
        assertEquals(StatutExpedition.LIVREE, expedition.statut());
    }

    @Test
    void notifieChaqueAbonneApresUneTransitionEtRespecteLeDesabonnement() {
        Expedition expedition = new Expedition(new Colis("ET-2", 1));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 10, new TarifStandard()));
        List<ChangementEtat> notifications = new ArrayList<>();
        var observer = (net.omaima.domain.observer.ExpeditionObserver)
                (source, changement) -> notifications.add(changement);
        expedition.abonner(observer);

        expedition.expedier();
        assertEquals(1, notifications.size());
        assertEquals(StatutExpedition.EN_TRANSIT, notifications.getFirst().nouvelEtat());

        expedition.desabonner(observer);
        expedition.confirmerLivraison();
        assertEquals(1, notifications.size());
    }

    @Test
    void unObserverDefaillantNeFaitPasEchouerLaTransitionMetier() {
        Expedition expedition = new Expedition(new Colis("ET-3", 1));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 10, new TarifStandard()));
        expedition.abonner((source, changement) -> { throw new IllegalStateException("panne observer"); });

        assertDoesNotThrow(expedition::expedier);
        assertEquals(StatutExpedition.EN_TRANSIT, expedition.statut());
    }
}
