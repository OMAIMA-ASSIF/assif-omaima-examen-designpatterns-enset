package domain;

import net.omaima.domain.enums.TypeSite;
import net.omaima.domain.model.Colis;
import net.omaima.domain.model.Expedition;
import net.omaima.domain.model.Site;
import net.omaima.domain.model.Troncon;
import net.omaima.domain.option.OptionManutentionSpeciale;
import net.omaima.domain.option.OptionSuiviRenforce;
import net.omaima.domain.tarification.AdaptateurAncienCalculateur;
import net.omaima.domain.tarification.TarifExpress;
import net.omaima.domain.tarification.TarifStandard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TarificationEtItineraireTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
    private final Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);

    @Test
    void calculeLesTarifsStandardEtExpressSelonLesFormulesDuSujet() {
        Troncon standard = new Troncon(casa, rabat, 90, new TarifStandard());
        Troncon express = new Troncon(rabat, kenitra, 45, new TarifExpress());
        Colis colis = new Colis("C-1", 2.5);

        assertEquals(15.95, standard.calculerCout(colis), 0.000001);
        assertEquals(20.40, express.calculerCout(colis), 0.000001);
    }

    @Test
    void adapteLesGrammesEtCentimesEtArronditAuGrammeLePlusProche() {
        AdaptateurAncienCalculateur adapter = new AdaptateurAncienCalculateur(
                (poidsGrammes, distanceKm) -> poidsGrammes + (int) distanceKm);

        assertEquals(24.35, adapter.calculerPrix(2.3454, 90), 0.000001);
        assertEquals(24.36, adapter.calculerPrix(2.3456, 90), 0.000001);
    }

    @Test
    void permetDeRemplacerLaStrategieSansModifierLeTroncon() {
        Troncon troncon = new Troncon(casa, rabat, 90, new TarifStandard());
        Colis colis = new Colis("C-2", 2.5);
        assertEquals(15.95, troncon.calculerCout(colis), 0.000001);

        troncon.remplacerPolitiqueTarifaire(new TarifExpress());
        assertEquals(25.80, troncon.calculerCout(colis), 0.000001);
    }

    @Test
    void cumuleLesDecorateursEtLesSupplements() {
        Expedition expedition = new Expedition(new Colis("C-3", 2.5));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 90, new TarifStandard()));
        expedition.ajouterTroncon(new Troncon(rabat, kenitra, 45, new TarifExpress()));
        expedition.ajouterOption(1, new OptionSuiviRenforce());
        expedition.ajouterOption(1, new OptionManutentionSpeciale());

        assertEquals(46.35, expedition.estimerCout(), 0.000001);
    }

    @Test
    void refuseUnTronconDeDistanceNulleEtUnItineraireDiscontinu() {
        assertThrows(IllegalArgumentException.class,
                () -> new Troncon(casa, rabat, 0, new TarifStandard()));

        Expedition expedition = new Expedition(new Colis("C-4", 1.0));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 10, new TarifStandard()));
        Site fes = new Site("FES", "Fès", TypeSite.CENTRE_TRI);
        assertThrows(IllegalArgumentException.class,
                () -> expedition.ajouterTroncon(new Troncon(fes, kenitra, 20, new TarifStandard())));
        assertEquals(1, expedition.itineraire().size());
    }

    @Test
    void valideLesDonneesDesSitesEtColis() {
        assertThrows(IllegalArgumentException.class, () -> new Colis("C-5", 0));
        assertThrows(IllegalArgumentException.class, () -> new Colis(" ", 1));
        assertThrows(IllegalArgumentException.class, () -> new Site(" ", "Rabat", TypeSite.DEPOT));
    }
}
