package net.omaima.aop;

import net.omaima.security.RequiresRole;
import net.omaima.security.SecurityContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

@Aspect
@Component
@Order(2)
public class ControleAccesAspect {
    /** Vérifie le rôle avant d'exécuter le cas d'utilisation protégé. */
    @Around("@annotation(requiresRole)")
    public Object verifierAutorisation(ProceedingJoinPoint joinPoint, RequiresRole requiresRole) throws Throwable {
        if (SecurityContext.roleCourant() != requiresRole.value()) {
            throw new SecurityException("Accès refusé : le rôle " + requiresRole.value() + " est requis.");
        }
        return joinPoint.proceed();
    }
}
