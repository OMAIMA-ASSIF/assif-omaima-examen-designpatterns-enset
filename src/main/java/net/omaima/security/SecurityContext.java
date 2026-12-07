package net.omaima.security;

/** Contexte de démonstration basé sur ThreadLocal ; à remplacer en production par l'identité authentifiée. */
public final class SecurityContext {
    private static final ThreadLocal<Role> ROLE_COURANT = ThreadLocal.withInitial(() -> Role.ANONYME);

    private SecurityContext() {
    }

    public static Role roleCourant() {
        return ROLE_COURANT.get();
    }

    public static void definirRole(Role role) {
        ROLE_COURANT.set(role == null ? Role.ANONYME : role);
    }

    public static void nettoyer() {
        ROLE_COURANT.remove();
    }
}
