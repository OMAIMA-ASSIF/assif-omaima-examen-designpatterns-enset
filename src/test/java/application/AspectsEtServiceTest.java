package application;

import net.omaima.application.ExpeditionService;
import net.omaima.config.AppConfig;
import net.omaima.domain.enums.StatutExpedition;
import net.omaima.domain.enums.TypeSite;
import net.omaima.domain.model.Colis;
import net.omaima.domain.model.Site;
import net.omaima.domain.model.Troncon;
import net.omaima.domain.tarification.TarifStandard;
import net.omaima.security.Role;
import net.omaima.security.SecurityContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

class AspectsEtServiceTest {
    @AfterEach
    void nettoyerContexteSecurite() {
        SecurityContext.nettoyer();
    }

    @Test
    void unUtilisateurSansRoleAgentNePeutPasExpedierEtAucunEtatNeChange() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            ExpeditionService service = context.getBean(ExpeditionService.class);
            String reference = preparerExpedition(service, "SEC-1");

            SecurityContext.definirRole(Role.CLIENT);
            assertThrows(SecurityException.class, () -> service.expedier(reference));
            assertEquals(StatutExpedition.PREPARATION, service.obtenirStatut(reference));
        }
    }

    @Test
    void leRoleAgentPeutExpedierPuisConfirmerLaLivraison() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            ExpeditionService service = context.getBean(ExpeditionService.class);
            String reference = preparerExpedition(service, "SEC-2");

            SecurityContext.definirRole(Role.AGENT);
            service.expedier(reference);
            assertEquals(StatutExpedition.EN_TRANSIT, service.obtenirStatut(reference));
            service.confirmerLivraison(reference);
            assertEquals(StatutExpedition.LIVREE, service.obtenirStatut(reference));
        }
    }

    @Test
    void unAgentNePeutPasConfirmerUneLivraisonAvantExpedition() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            ExpeditionService service = context.getBean(ExpeditionService.class);
            String reference = preparerExpedition(service, "SEC-3");
            SecurityContext.definirRole(Role.AGENT);

            assertThrows(IllegalStateException.class, () -> service.confirmerLivraison(reference));
            assertEquals(StatutExpedition.PREPARATION, service.obtenirStatut(reference));
        }
    }

    private String preparerExpedition(ExpeditionService service, String reference) {
        String ref = service.creerExpedition(new Colis(reference, 2.0));
        Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        service.ajouterTroncon(ref, new Troncon(casa, rabat, 90, new TarifStandard()));
        return ref;
    }
}
